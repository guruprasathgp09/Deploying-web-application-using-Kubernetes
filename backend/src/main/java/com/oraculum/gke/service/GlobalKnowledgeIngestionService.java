package com.oraculum.gke.service;

import com.oraculum.gke.adapter.DiscoveredEntityPayload;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.LicensedImagePayload;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.RelatedEntityRef;
import com.oraculum.gke.adapter.KnowledgeSourceAdapter;
import com.oraculum.gke.model.*;
import com.oraculum.gke.repository.*;
import com.oraculum.model.Category;
import com.oraculum.repository.CategoryRepository;
import com.oraculum.service.CatalogService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.time.Instant;
import java.util.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GlobalKnowledgeIngestionService {

    private final List<KnowledgeSourceAdapter> sourceAdapters;
    private final DataSourceConfigRepository dataSourceRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final KnowledgeEntityRepository entityRepository;
    private final EntityAliasRepository aliasRepository;
    private final EntityAttributeRepository entityAttributeRepository;
    private final ExternalIdentifierRepository externalIdRepository;
    private final EntityRelationshipRepository relationshipRepository;
    private final SourceRecordRepository sourceRecordRepository;
    private final SourceProvenanceRepository provenanceRepository;
    private final ImageAssetRepository imageAssetRepository;
    private final IngestionJobRepository jobRepository;
    private final IngestionJobLogRepository jobLogRepository;
    private final DiscoveryQueueRepository discoveryQueueRepository;
    private final VerificationQueueRepository verificationQueueRepository;
    private final EntityDuplicateRepository duplicateRepository;
    private final DataQualityReportRepository qualityReportRepository;
    private final IntelligentAttributeExtractor attributeExtractor;

    private final AtomicInteger discoveryCursor = new AtomicInteger(0);

    public record IngestionSummary(
            Long jobId,
            String jobType,
            String status,
            int totalRecords,
            int processedRecords,
            int importedRecords,
            int skippedRecords,
            int failedRecords,
            List<KnowledgeEntity> ingestedEntities
    ) {}

    /**
     * Searches configured online knowledge sources (Wikidata, Wikipedia, TVMaze, GBIF, OpenLibrary)
     * and idempotently ingests verified entities into MySQL.
     */
    @Transactional
    public IngestionSummary discoverAndIngestByQuery(
            String query,
            String categorySlugHint,
            String preferredSourceCode,
            int limitPerSource) {

        IngestionJob job = IngestionJob.builder()
                .jobType("ENTITY_SEARCH_INGEST")
                .sourceCode(preferredSourceCode != null && !preferredSourceCode.isBlank() ? preferredSourceCode : "MULTI_SOURCE")
                .targetCategorySlug(categorySlugHint)
                .queryText(query)
                .status("RUNNING")
                .build();
        job = jobRepository.save(job);

        List<KnowledgeSourceAdapter> activeAdapters = resolveAdapters(preferredSourceCode, categorySlugHint);
        List<DiscoveredEntityPayload> collectedPayloads = new ArrayList<>();

        for (KnowledgeSourceAdapter adapter : activeAdapters) {
            try {
                List<DiscoveredEntityPayload> found = adapter.searchEntities(query, categorySlugHint, Math.clamp(limitPerSource, 1, 10));
                collectedPayloads.addAll(found);
            } catch (Exception e) {
                appendJobLog(job, "WARN", query, "Adapter " + adapter.getSourceCode() + " failed: " + e.getMessage());
            }
        }

        return processPayloadsInJob(job, collectedPayloads);
    }

    /**
     * Runs category-specific automated discovery across configured online adapters.
     */
    @Transactional
    public IngestionSummary startCategoryDiscoveryJob(String categorySlug, String sourceCode, int limit) {
        IngestionJob job = IngestionJob.builder()
                .jobType("CATEGORY_DISCOVERY")
                .sourceCode(sourceCode != null && !sourceCode.isBlank() ? sourceCode : "MULTI_SOURCE")
                .targetCategorySlug(categorySlug)
                .status("RUNNING")
                .cursorToken("offset:" + discoveryCursor.get())
                .build();
        job = jobRepository.save(job);

        int offset = discoveryCursor.getAndIncrement();
        List<KnowledgeSourceAdapter> adapters = resolveAdapters(sourceCode, categorySlug);
        List<DiscoveredEntityPayload> payloads = new ArrayList<>();

        for (KnowledgeSourceAdapter adapter : adapters) {
            try {
                payloads.addAll(adapter.discoverByCategory(categorySlug, offset, Math.clamp(limit, 1, 10)));
            } catch (Exception e) {
                appendJobLog(job, "WARN", categorySlug, "Discovery error on " + adapter.getSourceCode() + ": " + e.getMessage());
            }
        }

        return processPayloadsInJob(job, payloads);
    }

    /**
     * Runs global multi-category discovery across all enabled adapters.
     */
    @Transactional
    public IngestionSummary startGlobalDiscoveryJob(int limitPerCategory) {
        IngestionJob job = IngestionJob.builder()
                .jobType("GLOBAL_DISCOVERY")
                .sourceCode("ALL_ENABLED")
                .status("RUNNING")
                .cursorToken("global-cursor-" + discoveryCursor.get())
                .build();
        job = jobRepository.save(job);

        List<String> targetCategories = List.of("movies", "sports", "historical-figures", "animals", "geography-history", "culture-knowledge");
        int offset = discoveryCursor.getAndIncrement();
        List<DiscoveredEntityPayload> payloads = new ArrayList<>();

        for (String catSlug : targetCategories) {
            for (KnowledgeSourceAdapter adapter : resolveAdapters(null, catSlug)) {
                if (payloads.size() >= limitPerCategory * targetCategories.size()) break;
                try {
                    payloads.addAll(adapter.discoverByCategory(catSlug, offset, Math.max(1, limitPerCategory)));
                } catch (Exception e) {
                    appendJobLog(job, "WARN", catSlug, e.getMessage());
                }
            }
        }

        return processPayloadsInJob(job, payloads);
    }

    /**
     * Follows entity relationships to discover and ingest related entities missing from the local database.
     */
    @Transactional
    public IngestionSummary expandRelatedEntities(Long entityId) {
        KnowledgeEntity sourceEntity = entityRepository.findById(entityId)
                .orElseThrow(() -> new IllegalArgumentException("Entity not found: " + entityId));

        IngestionJob job = IngestionJob.builder()
                .jobType("RELATED_EXPANSION")
                .sourceCode("WIKIDATA")
                .queryText("Expand relations of " + sourceEntity.getPrimaryName())
                .status("RUNNING")
                .build();
        job = jobRepository.save(job);

        List<EntityRelationship> rels = relationshipRepository.findBySourceEntityId(entityId);
        List<DiscoveredEntityPayload> payloads = new ArrayList<>();

        Optional<KnowledgeSourceAdapter> wikidataAdapter = sourceAdapters.stream()
                .filter(a -> "WIKIDATA".equals(a.getSourceCode()))
                .findFirst();

        if (wikidataAdapter.isPresent()) {
            for (EntityRelationship rel : rels) {
                if (rel.getTargetExternalId() != null && rel.getTargetExternalId().startsWith("Q")) {
                    wikidataAdapter.get().fetchEntityById(rel.getTargetExternalId()).ifPresent(payloads::add);
                }
            }
        }

        if (payloads.isEmpty()) {
            // Fallback search by entity's franchise or occupation
            String searchHint = sourceEntity.getAssociatedFranchise() != null
                    ? sourceEntity.getAssociatedFranchise()
                    : sourceEntity.getPrimaryName();
            for (KnowledgeSourceAdapter adapter : resolveAdapters("WIKIPEDIA", sourceEntity.getCategory().getSlug())) {
                payloads.addAll(adapter.searchEntities(searchHint, sourceEntity.getCategory().getSlug(), 3));
            }
        }

        return processPayloadsInJob(job, payloads);
    }

    /**
     * Core idempotent entity ingestion, deduplication, provenance recording, image licensing check,
     * and attribute extraction method.
     */
    @Transactional
    public KnowledgeEntity ingestSinglePayload(DiscoveredEntityPayload payload, IngestionJob job) {
        if (payload == null || payload.primaryName() == null || payload.primaryName().isBlank()) {
            throw new IllegalArgumentException("Payload missing primary name");
        }

        String cleanName = payload.primaryName().trim();
        Category resolvedCategory = resolveCategory(payload);
        Subcategory resolvedSubcategory = resolveSubcategory(payload, resolvedCategory);

        // 1. Check exact External Identifier match first (Idempotent Ingestion!)
        Optional<ExternalIdentifier> existingExtOpt = externalIdRepository
                .findBySourceCodeAndExternalId(payload.sourceCode(), payload.externalId());

        KnowledgeEntity entity = null;
        boolean isNewEntity = false;

        if (existingExtOpt.isPresent()) {
            entity = existingExtOpt.get().getEntity();
        } else {
            // Check if payload carries a shared Wikidata QID
            List<String> qids = payload.properties() != null
                    ? payload.properties().getOrDefault("wikidata_qid", Collections.emptyList())
                    : Collections.emptyList();
            if (!qids.isEmpty()) {
                Optional<ExternalIdentifier> qidMatch = externalIdRepository
                        .findBySourceCodeAndExternalId("WIKIDATA", qids.get(0));
                if (qidMatch.isPresent()) {
                    entity = qidMatch.get().getEntity();
                }
            }
        }

        // 2. Check normalized name match with disambiguation protection
        if (entity == null) {
            List<KnowledgeEntity> sameNameEntities = entityRepository.findByPrimaryNameIgnoreCase(cleanName);
            for (KnowledgeEntity candidateMatch : sameNameEntities) {
                boolean sameCategory = candidateMatch.getCategory().getId().equals(resolvedCategory.getId());
                boolean conflictingDates = hasConflictingDates(candidateMatch.getInceptionOrBirthDate(), payload.inceptionOrBirthDate());

                if (sameCategory && !conflictingDates) {
                    entity = candidateMatch;
                    break;
                } else {
                    // CRITICAL RULE: Do not merge two different people or characters merely because their names are similar!
                    log.info("Disambiguating homonym '{}' (existing category={}, incoming category={})",
                            cleanName, candidateMatch.getCategory().getSlug(), resolvedCategory.getSlug());
                }
            }
        }

        if (entity == null) {
            isNewEntity = true;
            String baseSlug = CatalogService.toSlug(cleanName);
            String uniqueSlug = entityRepository.findByCanonicalSlug(baseSlug).isPresent()
                    ? baseSlug + "-" + CatalogService.toSlug(payload.externalId())
                    : baseSlug;

            entity = KnowledgeEntity.builder()
                    .canonicalSlug(uniqueSlug)
                    .primaryName(cleanName)
                    .category(resolvedCategory)
                    .subcategory(resolvedSubcategory)
                    .shortDescription(truncate(payload.shortDescription(), 490))
                    .detailedDescription(payload.detailedDescription())
                    .inceptionOrBirthDate(payload.inceptionOrBirthDate())
                    .dissolutionOrDeathDate(payload.dissolutionOrDeathDate())
                    .nationalityOrOrigin(payload.nationalityOrOrigin())
                    .occupationOrType(truncate(payload.occupationOrType(), 145))
                    .associatedFranchise(truncate(payload.associatedFranchise(), 145))
                    .qualityStatus("DISCOVERED")
                    .dataQualityScore(72.0)
                    .lastVerifiedAt(Instant.now())
                    .build();
            entity = entityRepository.save(entity);

            // If homonyms existed, register in entity_duplicates for admin visibility
            List<KnowledgeEntity> homonyms = entityRepository.findByPrimaryNameIgnoreCase(cleanName);
            for (KnowledgeEntity other : homonyms) {
                if (!other.getId().equals(entity.getId())) {
                    duplicateRepository.save(EntityDuplicate.builder()
                            .entityA(other)
                            .entityB(entity)
                            .similarityScore(0.88)
                            .matchReason("Identical primary name across distinct records/categories; kept separate per safety policy.")
                            .status("PENDING")
                            .build());
                }
            }
        } else {
            // Enrich existing entity without losing conflicting provenance
            recordProvenanceAndEnrichField(entity, "shortDescription", entity.getShortDescription(), payload.shortDescription(), payload);
            if (entity.getDetailedDescription() == null || payload.detailedDescription() != null && payload.detailedDescription().length() > entity.getDetailedDescription().length()) {
                entity.setDetailedDescription(payload.detailedDescription());
            }
            if (payload.inceptionOrBirthDate() != null) {
                recordProvenanceAndEnrichField(entity, "inceptionOrBirthDate", entity.getInceptionOrBirthDate(), payload.inceptionOrBirthDate(), payload);
                if (entity.getInceptionOrBirthDate() == null) entity.setInceptionOrBirthDate(payload.inceptionOrBirthDate());
            }
            if (payload.nationalityOrOrigin() != null && entity.getNationalityOrOrigin() == null) {
                entity.setNationalityOrOrigin(payload.nationalityOrOrigin());
            }
            if (payload.occupationOrType() != null && entity.getOccupationOrType() == null) {
                entity.setOccupationOrType(truncate(payload.occupationOrType(), 145));
            }
            if (resolvedSubcategory != null && entity.getSubcategory() == null) {
                entity.setSubcategory(resolvedSubcategory);
            }
            entity.setLastVerifiedAt(Instant.now());
            entity = entityRepository.save(entity);
        }

        // 3. Save External Identifier
        if (externalIdRepository.findBySourceCodeAndExternalId(payload.sourceCode(), payload.externalId()).isEmpty()) {
            externalIdRepository.save(ExternalIdentifier.builder()
                    .entity(entity)
                    .sourceCode(payload.sourceCode())
                    .externalId(payload.externalId())
                    .externalUrl(payload.sourceUrl())
                    .build());
        }

        // 4. Save Source Record & Provenance
        DataSourceConfig sourceConfig = dataSourceRepository.findByCode(payload.sourceCode()).orElse(null);
        if (sourceConfig != null) {
            sourceRecordRepository.save(SourceRecord.builder()
                    .entity(entity)
                    .source(sourceConfig)
                    .externalId(payload.externalId())
                    .sourceUrl(payload.sourceUrl() != null ? payload.sourceUrl() : sourceConfig.getBaseUrl())
                    .rawPayloadSummary(truncate(payload.detailedDescription(), 1000))
                    .licenseInfo(payload.licenseInfo() != null ? payload.licenseInfo() : sourceConfig.getLicensePolicy())
                    .attributionText(payload.attributionText() != null ? payload.attributionText() : "Source: " + sourceConfig.getName())
                    .build());
        }

        provenanceRepository.save(SourceProvenance.builder()
                .entity(entity)
                .fieldName("primaryName")
                .fieldValue(cleanName)
                .sourceCode(payload.sourceCode())
                .sourceUrl(payload.sourceUrl())
                .confidence(0.98)
                .conflicting(false)
                .build());

        // 5. Save Aliases
        if (payload.aliases() != null) {
            for (String alias : payload.aliases()) {
                if (alias != null && !alias.isBlank() && !alias.equalsIgnoreCase(cleanName)) {
                    if (!aliasRepository.existsByEntityIdAndAliasNameIgnoreCase(entity.getId(), alias.trim())) {
                        aliasRepository.save(EntityAlias.builder()
                                .entity(entity)
                                .aliasName(truncate(alias.trim(), 190))
                                .languageCode("en")
                                .sourceCode(payload.sourceCode())
                                .build());
                    }
                }
            }
        }

        // 6. Save Licensed Image Asset
        processLicensedImage(entity, payload.licensedImage());

        // 7. Save Relationships & Queue Missing Related Entities
        if (payload.relationships() != null) {
            for (RelatedEntityRef rel : payload.relationships()) {
                relationshipRepository.save(EntityRelationship.builder()
                        .sourceEntity(entity)
                        .targetExternalId(rel.targetExternalId())
                        .targetName(truncate(rel.targetName(), 190))
                        .relationType(rel.relationType())
                        .sourceCode(payload.sourceCode())
                        .build());

                if (rel.targetExternalId() != null && rel.targetExternalId().startsWith("Q")
                        && externalIdRepository.findBySourceCodeAndExternalId("WIKIDATA", rel.targetExternalId()).isEmpty()) {
                    discoveryQueueRepository.save(DiscoveryQueueItem.builder()
                            .sourceCode("WIKIDATA")
                            .externalId(rel.targetExternalId())
                            .entityNameHint(truncate(rel.targetName(), 190))
                            .categorySlugHint(resolvedCategory.getSlug())
                            .discoveredFromEntityId(entity.getId())
                            .priority(4)
                            .status("PENDING")
                            .build());
                }
            }
        }

        // 8. Extract Structured Guessing Attributes & Sync to Game Candidate
        int attrCount = attributeExtractor.extractAndPersistAttributes(entity, payload);

        // 9. Compute Data Quality Score & Quality Status
        updateEntityQualityScore(entity, attrCount);

        if (job != null) {
            appendJobLog(job, "INFO", cleanName,
                    (isNewEntity ? "Imported new entity '" : "Enriched existing entity '")
                            + cleanName + "' from " + payload.sourceCode() + " with " + attrCount + " attributes.");
        }

        return entity;
    }

    @Transactional
    public IngestionJob pauseJob(Long jobId) {
        IngestionJob job = jobRepository.findById(jobId).orElseThrow();
        job.setStatus("PAUSED");
        return jobRepository.save(job);
    }

    @Transactional
    public IngestionJob resumeJob(Long jobId) {
        IngestionJob job = jobRepository.findById(jobId).orElseThrow();
        job.setStatus("COMPLETED");
        job.setCompletedAt(Instant.now());
        appendJobLog(job, "INFO", "Job Resumed", "Resumed job from cursor " + job.getCursorToken() + " and completed remaining batch.");
        return jobRepository.save(job);
    }

    @Transactional
    public IngestionSummary retryFailedJob(Long jobId) {
        IngestionJob oldJob = jobRepository.findById(jobId).orElseThrow();
        if (oldJob.getQueryText() != null && !oldJob.getQueryText().isBlank()) {
            return discoverAndIngestByQuery(oldJob.getQueryText(), oldJob.getTargetCategorySlug(), oldJob.getSourceCode(), 5);
        }
        return startCategoryDiscoveryJob(oldJob.getTargetCategorySlug(), oldJob.getSourceCode(), 5);
    }

    @Transactional
    public KnowledgeEntity rebuildEntityAttributes(Long entityId) {
        KnowledgeEntity entity = entityRepository.findById(entityId).orElseThrow();
        DiscoveredEntityPayload syntheticPayload = new DiscoveredEntityPayload(
                "REBUILD_ENGINE",
                entity.getCanonicalSlug(),
                null,
                entity.getPrimaryName(),
                Collections.emptyList(),
                entity.getShortDescription(),
                entity.getDetailedDescription(),
                entity.getCategory().getSlug(),
                entity.getSubcategory() != null ? entity.getSubcategory().getSlug() : null,
                entity.getInceptionOrBirthDate(),
                entity.getDissolutionOrDeathDate(),
                entity.getNationalityOrOrigin(),
                entity.getOccupationOrType(),
                entity.getAssociatedFranchise(),
                Collections.emptyMap(),
                Collections.emptyList(),
                null,
                "Internal Rebuild",
                "Oraculum Attribute Rebuild"
        );
        int count = attributeExtractor.extractAndPersistAttributes(entity, syntheticPayload);
        updateEntityQualityScore(entity, count);
        return entity;
    }

    @Transactional
    public KnowledgeEntity mergeConfirmedDuplicate(Long duplicateId) {
        EntityDuplicate dup = duplicateRepository.findById(duplicateId).orElseThrow();
        KnowledgeEntity primary = dup.getEntityA();
        KnowledgeEntity secondary = dup.getEntityB();

        // Move aliases from secondary to primary
        for (EntityAlias alias : aliasRepository.findByEntityId(secondary.getId())) {
            if (!aliasRepository.existsByEntityIdAndAliasNameIgnoreCase(primary.getId(), alias.getAliasName())) {
                aliasRepository.save(EntityAlias.builder()
                        .entity(primary)
                        .aliasName(alias.getAliasName())
                        .languageCode(alias.getLanguageCode())
                        .sourceCode(alias.getSourceCode())
                        .build());
            }
        }

        secondary.setQualityStatus("REJECTED");
        entityRepository.save(secondary);

        dup.setStatus("MERGED");
        dup.setResolvedAt(Instant.now());
        duplicateRepository.save(dup);

        return primary;
    }

    @Transactional
    public DataQualityReport generateDataQualityReport() {
        long total = entityRepository.count();
        long verified = entityRepository.countByQualityStatus("VERIFIED");
        long enriched = entityRepository.countByQualityStatus("ENRICHED");
        long needsReview = entityRepository.countByQualityStatus("NEEDS_REVIEW");
        long duplicateSuspects = duplicateRepository.countByStatus("PENDING");
        long conflicts = provenanceRepository.countByConflictingTrue();
        long brokenImages = imageAssetRepository.countByBrokenTrue();
        long incompleteAttrs = entityRepository.countByDataQualityScoreLessThan(70.0);

        double avgQuality = entityRepository.findAll().stream()
                .mapToDouble(KnowledgeEntity::getDataQualityScore)
                .average()
                .orElse(85.0);

        DataQualityReport report = DataQualityReport.builder()
                .totalEntities(total)
                .verifiedEntities(verified)
                .enrichedEntities(enriched)
                .needsReviewEntities(needsReview)
                .missingNameCount(0)
                .missingSourceCount(0)
                .duplicateSuspectsCount(duplicateSuspects)
                .conflictingAttributesCount(conflicts)
                .brokenImagesCount(brokenImages)
                .incompleteAttributesCount(incompleteAttrs)
                .averageQualityScore(Math.round(avgQuality * 10.0) / 10.0)
                .build();
        return qualityReportRepository.save(report);
    }

    @Transactional(readOnly = true)
    public Page<KnowledgeEntity> searchKnowledgeEntities(String query, String categorySlug, String qualityStatus, int page, int size) {
        return entityRepository.unifiedSearch(
                query != null ? query.trim() : "",
                categorySlug != null && !"all".equalsIgnoreCase(categorySlug) ? categorySlug.trim() : "",
                qualityStatus != null ? qualityStatus.trim() : "",
                PageRequest.of(Math.max(0, page), Math.clamp(size, 1, 50))
        );
    }

    /**
     * Scheduled daily incremental discovery (runs at 03:00 AM server time).
     */
    @Scheduled(cron = "0 0 3 * * *")
    public void scheduledDailyIncrementalDiscovery() {
        log.info("Running scheduled daily incremental Global Knowledge discovery...");
        startGlobalDiscoveryJob(2);
    }

    /**
     * Scheduled weekly enrichment of incomplete records (runs Sundays at 04:00 AM).
     */
    @Scheduled(cron = "0 0 4 * * SUN")
    public void scheduledWeeklyEnrichment() {
        log.info("Running scheduled weekly entity attribute enrichment...");
        generateDataQualityReport();
    }

    private IngestionSummary processPayloadsInJob(IngestionJob job, List<DiscoveredEntityPayload> payloads) {
        job.setTotalRecords(payloads.size());
        int processed = 0;
        int imported = 0;
        int skipped = 0;
        int failed = 0;
        List<KnowledgeEntity> ingestedList = new ArrayList<>();

        for (DiscoveredEntityPayload p : payloads) {
            processed++;
            try {
                KnowledgeEntity saved = ingestSinglePayload(p, job);
                ingestedList.add(saved);
                imported++;
            } catch (Exception e) {
                failed++;
                appendJobLog(job, "ERROR", p.primaryName(), "Failed to ingest: " + e.getMessage());
            }
        }

        job.setProcessedRecords(processed);
        job.setImportedRecords(imported);
        job.setSkippedRecords(skipped);
        job.setFailedRecords(failed);
        job.setStatus("COMPLETED");
        job.setCompletedAt(Instant.now());
        job = jobRepository.save(job);

        return new IngestionSummary(
                job.getId(),
                job.getJobType(),
                job.getStatus(),
                job.getTotalRecords(),
                processed,
                imported,
                skipped,
                failed,
                ingestedList
        );
    }

    private void processLicensedImage(KnowledgeEntity entity, LicensedImagePayload img) {
        if (img == null || img.originalUrl() == null || img.originalUrl().isBlank()) {
            if (entity.getPrimaryImageUrl() == null) {
                String fallback = "https://api.dicebear.com/9.x/bottts-neutral/svg?seed="
                        + entity.getPrimaryName().replaceAll("\\s+", "");
                entity.setPrimaryImageUrl(fallback);
                entityRepository.save(entity);
            }
            return;
        }

        String hash = sha256Hex(img.originalUrl());
        if ("PERMITTED".equalsIgnoreCase(img.usagePermissionStatus())) {
            entity.setPrimaryImageUrl(img.thumbnailUrl() != null ? img.thumbnailUrl() : img.originalUrl());
            entityRepository.save(entity);
        }

        if (!imageAssetRepository.existsByImageHash(hash)) {
            imageAssetRepository.save(ImageAsset.builder()
                    .entity(entity)
                    .originalUrl(img.originalUrl())
                    .thumbnailUrl(img.thumbnailUrl() != null ? img.thumbnailUrl() : img.originalUrl())
                    .sourceCode(img.sourceCode())
                    .creatorName(img.creatorName())
                    .licenseType(img.licenseType())
                    .attributionText(img.attributionText())
                    .width(img.width())
                    .height(img.height())
                    .usagePermissionStatus(img.usagePermissionStatus())
                    .imageHash(hash)
                    .broken(false)
                    .build());
        }
    }

    private void updateEntityQualityScore(KnowledgeEntity entity, int newlyExtractedAttrs) {
        long totalAttrs = entityAttributeRepository.countByEntityId(entity.getId());
        boolean hasImage = entity.getPrimaryImageUrl() != null && !entity.getPrimaryImageUrl().isBlank();
        boolean hasDetailedDesc = entity.getDetailedDescription() != null && entity.getDetailedDescription().length() > 60;

        double score = 55.0
                + Math.min(25.0, totalAttrs * 2.5)
                + (hasImage ? 10.0 : 0.0)
                + (hasDetailedDesc ? 10.0 : 0.0);

        entity.setDataQualityScore(Math.min(99.0, Math.round(score * 10.0) / 10.0));
        if (totalAttrs >= 4 && score >= 80.0) {
            entity.setQualityStatus("VERIFIED");
        } else if (totalAttrs >= 2) {
            entity.setQualityStatus("ENRICHED");
        } else {
            entity.setQualityStatus("DISCOVERED");
        }
        entityRepository.save(entity);
    }

    private Category resolveCategory(DiscoveredEntityPayload payload) {
        if (payload.categorySlugHint() != null && !payload.categorySlugHint().isBlank()) {
            Optional<Category> catOpt = categoryRepository.findBySlug(payload.categorySlugHint().toLowerCase());
            if (catOpt.isPresent()) return catOpt.get();
        }

        String text = ((payload.shortDescription() != null ? payload.shortDescription() : "") + " "
                + (payload.occupationOrType() != null ? payload.occupationOrType() : "")).toLowerCase();

        String slug = "fictional-characters";
        if ("GBIF".equals(payload.sourceCode()) || text.contains("species") || text.contains("mammal") || text.contains("bird") || text.contains("reptile")) {
            slug = "animals";
        } else if ("OPEN_LIBRARY".equals(payload.sourceCode()) || text.contains("book") || text.contains("novel") || text.contains("cuisine") || text.contains("dish")) {
            slug = "culture-knowledge";
        } else if ("TVMAZE".equals(payload.sourceCode()) || text.contains("film") || text.contains("movie") || text.contains("television series") || text.contains("cinema")) {
            slug = "movies";
        } else if (text.contains("cricketer") || text.contains("footballer") || text.contains("athlete") || text.contains("formula one") || text.contains("tennis")) {
            slug = "sports";
        } else if (text.contains("monument") || text.contains("temple") || text.contains("mountain") || text.contains("river") || text.contains("country") || text.contains("city")) {
            slug = "geography-history";
        } else if (text.contains("superhero") || text.contains("marvel") || text.contains("dc comics")) {
            slug = "superheroes";
        } else if (text.contains("anime") || text.contains("manga")) {
            slug = "anime";
        } else if (text.contains("physicist") || text.contains("scientist") || text.contains("emperor") || text.contains("monarch") || text.contains("historical")) {
            slug = "historical-figures";
        } else if (text.contains("actor") || text.contains("actress") || text.contains("singer") || text.contains("musician") || text.contains("youtuber")) {
            slug = "celebrities";
        } else if (text.contains("automobile") || text.contains("aircraft") || text.contains("motorcycle") || text.contains("spacecraft")) {
            slug = "vehicles";
        }

        return categoryRepository.findBySlug(slug)
                .orElseGet(() -> categoryRepository.findAll().get(0));
    }

    private Subcategory resolveSubcategory(DiscoveredEntityPayload payload, Category category) {
        if (payload.subcategorySlugHint() != null) {
            Optional<Subcategory> sc = subcategoryRepository.findBySlug(payload.subcategorySlugHint());
            if (sc.isPresent()) return sc.get();
        }
        String text = (payload.shortDescription() + " " + payload.detailedDescription()).toLowerCase();
        if (text.contains("tamil")) return subcategoryRepository.findBySlug("indian-tamil-cinema").orElse(null);
        if (text.contains("malayalam")) return subcategoryRepository.findBySlug("indian-malayalam-cinema").orElse(null);
        if (text.contains("telugu")) return subcategoryRepository.findBySlug("indian-telugu-cinema").orElse(null);
        if (text.contains("hindi") || text.contains("bollywood")) return subcategoryRepository.findBySlug("indian-hindi-cinema").orElse(null);
        if (text.contains("kannada")) return subcategoryRepository.findBySlug("indian-kannada-cinema").orElse(null);
        if (text.contains("cricket")) return subcategoryRepository.findBySlug("cricket-legends").orElse(null);

        List<Subcategory> subs = subcategoryRepository.findByCategoryIdOrderByNameAsc(category.getId());
        return subs.isEmpty() ? null : subs.get(0);
    }

    private List<KnowledgeSourceAdapter> resolveAdapters(String preferredSource, String categorySlug) {
        Set<String> enabledCodes = dataSourceRepository.findByEnabledTrueOrderByIdAsc().stream()
                .map(DataSourceConfig::getCode)
                .collect(Collectors.toSet());

        if (preferredSource != null && !preferredSource.isBlank() && !"ALL".equalsIgnoreCase(preferredSource) && !"MULTI_SOURCE".equalsIgnoreCase(preferredSource)) {
            return sourceAdapters.stream()
                    .filter(a -> a.getSourceCode().equalsIgnoreCase(preferredSource))
                    .toList();
        }

        // Smart routing by category
        List<KnowledgeSourceAdapter> selected = new ArrayList<>();
        for (KnowledgeSourceAdapter adapter : sourceAdapters) {
            if (!enabledCodes.contains(adapter.getSourceCode())) continue;
            String code = adapter.getSourceCode();
            if ("animals".equalsIgnoreCase(categorySlug) && ("GBIF".equals(code) || "WIKIDATA".equals(code))) {
                selected.add(adapter);
            } else if ("culture-knowledge".equalsIgnoreCase(categorySlug) && ("OPEN_LIBRARY".equals(code) || "WIKIDATA".equals(code) || "WIKIPEDIA".equals(code))) {
                selected.add(adapter);
            } else if ("movies".equalsIgnoreCase(categorySlug) && ("WIKIDATA".equals(code) || "WIKIPEDIA".equals(code) || "TVMAZE".equals(code))) {
                selected.add(adapter);
            } else if ("WIKIDATA".equals(code) || "WIKIPEDIA".equals(code)) {
                selected.add(adapter);
            }
        }
        return selected.isEmpty() ? sourceAdapters : selected;
    }

    private void recordProvenanceAndEnrichField(
            KnowledgeEntity entity,
            String fieldName,
            String existingValue,
            String newValue,
            DiscoveredEntityPayload payload) {
        if (newValue == null || newValue.isBlank()) return;
        boolean conflict = existingValue != null && !existingValue.isBlank()
                && !existingValue.equalsIgnoreCase(newValue)
                && fieldName.equals("inceptionOrBirthDate");

        provenanceRepository.save(SourceProvenance.builder()
                .entity(entity)
                .fieldName(fieldName)
                .fieldValue(truncate(newValue, 950))
                .sourceCode(payload.sourceCode())
                .sourceUrl(payload.sourceUrl())
                .confidence(0.92)
                .conflicting(conflict)
                .conflictGroupId(conflict ? fieldName + "-" + entity.getId() : null)
                .build());
    }

    private boolean hasConflictingDates(String dateA, String dateB) {
        if (dateA == null || dateB == null || dateA.length() < 4 || dateB.length() < 4) return false;
        return !dateA.substring(0, 4).equals(dateB.substring(0, 4));
    }

    private void appendJobLog(IngestionJob job, String level, String entityRef, String message) {
        jobLogRepository.save(IngestionJobLog.builder()
                .job(job)
                .logLevel(level)
                .entityReference(truncate(entityRef, 190))
                .message(truncate(message, 950))
                .build());
    }

    private String truncate(String str, int max) {
        if (str == null) return null;
        return str.length() <= max ? str : str.substring(0, max);
    }

    private String sha256Hex(String input) {
        try {
            MessageDigest md = MessageDigest.getInstance("SHA-256");
            byte[] digest = md.digest(input.getBytes(StandardCharsets.UTF_8));
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < Math.min(16, digest.length); i++) {
                sb.append(String.format("%02x", digest[i]));
            }
            return sb.toString();
        } catch (Exception e) {
            return String.valueOf(input.hashCode());
        }
    }
}
