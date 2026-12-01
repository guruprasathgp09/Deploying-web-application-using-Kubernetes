package com.oraculum.gke.controller;

import com.oraculum.gke.dto.GkeDtos.*;
import com.oraculum.gke.model.*;
import com.oraculum.gke.repository.*;
import com.oraculum.gke.service.GlobalKnowledgeIngestionService;
import com.oraculum.gke.service.GlobalKnowledgeIngestionService.IngestionSummary;
import com.oraculum.repository.AttributeRepository;
import com.oraculum.repository.CategoryRepository;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.*;

@RestController
@RequiredArgsConstructor
@Tag(name = "Global Knowledge Engine (GKE)", description = "Automated multi-source discovery, enrichment, provenance, and unified entity search")
public class GlobalKnowledgeController {

    private final GlobalKnowledgeIngestionService ingestionService;
    private final KnowledgeEntityRepository entityRepository;
    private final EntityAliasRepository aliasRepository;
    private final ExternalIdentifierRepository externalIdRepository;
    private final EntityAttributeRepository entityAttributeRepository;
    private final EntityRelationshipRepository relationshipRepository;
    private final SourceProvenanceRepository provenanceRepository;
    private final ImageAssetRepository imageAssetRepository;
    private final DataSourceConfigRepository dataSourceRepository;
    private final IngestionJobRepository jobRepository;
    private final IngestionJobLogRepository jobLogRepository;
    private final EntityDuplicateRepository duplicateRepository;
    private final VerificationQueueRepository verificationQueueRepository;
    private final DiscoveryQueueRepository discoveryQueueRepository;
    private final DataQualityReportRepository qualityReportRepository;
    private final CategoryRepository categoryRepository;
    private final SubcategoryRepository subcategoryRepository;
    private final AttributeRepository attributeRepository;

    // ========================================================================
    // PUBLIC & GAME-INTEGRATED ENDPOINTS (/api/gke/**)
    // ========================================================================

    @GetMapping("/api/gke/entities/search")
    @Transactional(readOnly = true)
    @Operation(summary = "Unified search across entities by primary name, alias, category, franchise, or external ID")
    public ResponseEntity<Map<String, Object>> searchEntities(
            @RequestParam(name = "q", defaultValue = "") String query,
            @RequestParam(name = "category", required = false) String categorySlug,
            @RequestParam(name = "status", required = false) String qualityStatus,
            @RequestParam(name = "page", defaultValue = "0") int page,
            @RequestParam(name = "size", defaultValue = "20") int size) {

        Page<KnowledgeEntity> resultPage = ingestionService.searchKnowledgeEntities(query, categorySlug, qualityStatus, page, size);
        List<KnowledgeEntitySummaryDto> items = resultPage.getContent().stream()
                .map(this::toSummaryDto)
                .toList();

        return ResponseEntity.ok(Map.of(
                "items", items,
                "totalElements", resultPage.getTotalElements(),
                "totalPages", resultPage.getTotalPages(),
                "page", resultPage.getNumber()
        ));
    }

    @GetMapping("/api/gke/entities/{id}")
    @Transactional(readOnly = true)
    @Operation(summary = "Get full entity dossier including aliases, external IDs, attributes, relationships, provenance, and licensed images")
    public ResponseEntity<KnowledgeEntityDossierDto> getEntityDossier(@PathVariable Long id) {
        KnowledgeEntity entity = entityRepository.findById(id).orElseThrow();

        List<String> aliases = aliasRepository.findByEntityId(id).stream()
                .map(EntityAlias::getAliasName)
                .toList();

        List<ExternalIdDto> extIds = externalIdRepository.findByEntityId(id).stream()
                .map(x -> new ExternalIdDto(x.getSourceCode(), x.getExternalId(), x.getExternalUrl()))
                .toList();

        List<EntityAttributeDetailDto> attrs = entityAttributeRepository.findByEntityIdWithAttribute(id).stream()
                .map(ea -> new EntityAttributeDetailDto(
                        ea.getId(),
                        ea.getAttribute().getCode(),
                        ea.getAttribute().getName(),
                        ea.getTriStateValue(),
                        ea.getNumericValue(),
                        ea.getConfidenceScore(),
                        ea.getEvidenceText(),
                        ea.getSourceCode(),
                        ea.getExtractionMethod(),
                        ea.getVerificationStatus()
                ))
                .toList();

        List<RelationshipDto> rels = relationshipRepository.findBySourceEntityId(id).stream()
                .map(r -> new RelationshipDto(r.getId(), r.getTargetExternalId(), r.getTargetName(), r.getRelationType(), r.getSourceCode()))
                .toList();

        List<ProvenanceDto> prov = provenanceRepository.findByEntityIdOrderByRecordedAtDesc(id).stream()
                .map(p -> new ProvenanceDto(p.getId(), p.getFieldName(), p.getFieldValue(), p.getSourceCode(), p.getSourceUrl(), p.getConfidence(), p.isConflicting(), p.getRecordedAt()))
                .toList();

        List<ImageAssetDto> imgs = imageAssetRepository.findByEntityId(id).stream()
                .map(img -> new ImageAssetDto(img.getId(), img.getOriginalUrl(), img.getThumbnailUrl(), img.getSourceCode(), img.getCreatorName(), img.getLicenseType(), img.getAttributionText(), img.getUsagePermissionStatus(), img.isBroken()))
                .toList();

        return ResponseEntity.ok(new KnowledgeEntityDossierDto(
                toSummaryDto(entity),
                aliases,
                extIds,
                attrs,
                rels,
                prov,
                imgs
        ));
    }

    @PostMapping("/api/gke/discover/online")
    @Operation(summary = "Live online discovery: searches Wikidata, Wikipedia, TVMaze, GBIF, and OpenLibrary, enriches attributes, and adds to game knowledge base")
    public ResponseEntity<Map<String, Object>> discoverOnlineAndIngest(@Valid @RequestBody OnlineDiscoveryRequest request) {
        int limit = request.limit() != null ? Math.clamp(request.limit(), 1, 8) : 3;
        IngestionSummary summary = ingestionService.discoverAndIngestByQuery(
                request.query(),
                request.categorySlug(),
                request.sourceCode(),
                limit
        );

        List<KnowledgeEntitySummaryDto> discovered = summary.ingestedEntities().stream()
                .map(this::toSummaryDto)
                .toList();

        return ResponseEntity.ok(Map.of(
                "jobId", summary.jobId(),
                "status", summary.status(),
                "importedCount", summary.importedRecords(),
                "discoveredEntities", discovered,
                "message", discovered.isEmpty()
                        ? "No verified online matches found for '" + request.query() + "'."
                        : "Discovered, verified, and enriched " + discovered.size() + " entities from online knowledge sources!"
        ));
    }

    // ========================================================================
    // ADMIN GLOBAL KNOWLEDGE ENGINE MANAGEMENT (/api/admin/gke/**)
    // ========================================================================

    @GetMapping("/api/admin/gke/overview")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Transactional
    @Operation(summary = "Get complete Global Knowledge Engine telemetry, source distribution, jobs, logs, and quality metrics")
    public ResponseEntity<GkeAdminOverviewDto> getAdminOverview() {
        long totalEntities = entityRepository.count();
        long totalCategories = categoryRepository.count();
        long totalSubcategories = subcategoryRepository.count();
        long totalAttributes = attributeRepository.count();
        long totalImages = imageAssetRepository.count();
        long verifiedRecords = entityRepository.countByQualityStatus("VERIFIED");
        long enrichedRecords = entityRepository.countByQualityStatus("ENRICHED");
        long pendingVerification = verificationQueueRepository.countByStatus("PENDING");
        long duplicateCount = duplicateRepository.countByStatus("PENDING");
        long incompleteCount = entityRepository.countByDataQualityScoreLessThan(70.0);
        long discQueuePending = discoveryQueueRepository.countByStatus("PENDING");

        Map<String, Long> sourceDist = new LinkedHashMap<>();
        for (Object[] row : externalIdRepository.countGroupBySourceCode()) {
            sourceDist.put(String.valueOf(row[0]), ((Number) row[1]).longValue());
        }

        List<DataSourceDto> sources = dataSourceRepository.findAll().stream()
                .map(ds -> new DataSourceDto(
                        ds.getId(), ds.getCode(), ds.getName(), ds.getSourceType(), ds.getBaseUrl(),
                        ds.isEnabled(), ds.getRateLimitRpm(), ds.getDailyQuota(), ds.getRequestsToday(),
                        ds.getTotalRequests(), ds.getFailedRequests(), ds.isRequiresApiKey(),
                        ds.isApiKeyConfigured(), ds.getLicensePolicy(), ds.getLastSyncAt()
                ))
                .toList();

        List<IngestionJobDto> jobs = jobRepository.findTop20ByOrderByStartedAtDesc().stream()
                .map(this::toJobDto)
                .toList();

        long failedImports = jobs.stream().mapToLong(IngestionJobDto::failedRecords).sum();

        List<JobLogDto> logs = jobLogRepository.findTop50ByOrderByCreatedAtDesc().stream()
                .map(l -> new JobLogDto(l.getId(), l.getJob().getId(), l.getLogLevel(), l.getEntityReference(), l.getMessage(), l.getCreatedAt()))
                .toList();

        List<DuplicateSuspectDto> duplicates = duplicateRepository.findByStatusWithEntities("PENDING").stream()
                .map(d -> new DuplicateSuspectDto(
                        d.getId(),
                        d.getEntityA().getId(), d.getEntityA().getPrimaryName(), d.getEntityA().getCategory().getName(),
                        d.getEntityB().getId(), d.getEntityB().getPrimaryName(), d.getEntityB().getCategory().getName(),
                        d.getSimilarityScore(), d.getMatchReason(), d.getStatus()
                ))
                .toList();

        List<VerificationQueueDto> vqItems = verificationQueueRepository.findByStatusWithEntity("PENDING").stream()
                .map(v -> new VerificationQueueDto(
                        v.getId(), v.getEntity().getId(), v.getEntity().getPrimaryName(),
                        v.getIssueType(), v.getFieldOrAttribute(), v.getDetailsJson(), v.getStatus(), v.getCreatedAt()
                ))
                .toList();

        DataQualityReport report = qualityReportRepository.findFirstByOrderByGeneratedAtDesc()
                .orElseGet(ingestionService::generateDataQualityReport);

        DataQualityReportDto reportDto = new DataQualityReportDto(
                report.getId(), report.getTotalEntities(), report.getVerifiedEntities(),
                report.getEnrichedEntities(), report.getNeedsReviewEntities(),
                report.getDuplicateSuspectsCount(), report.getConflictingAttributesCount(),
                report.getBrokenImagesCount(), report.getIncompleteAttributesCount(),
                report.getAverageQualityScore(), report.getGeneratedAt()
        );

        return ResponseEntity.ok(new GkeAdminOverviewDto(
                totalEntities, totalCategories, totalSubcategories, totalAttributes, totalImages,
                verifiedRecords, enrichedRecords, pendingVerification, failedImports,
                duplicateCount, incompleteCount, discQueuePending, sourceDist,
                sources, jobs, logs, duplicates, vqItems, reportDto
        ));
    }

    @PostMapping("/api/admin/gke/sources/{code}/toggle")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Transactional
    @Operation(summary = "Enable or disable an online data source adapter")
    public ResponseEntity<DataSourceDto> toggleDataSource(@PathVariable String code) {
        DataSourceConfig ds = dataSourceRepository.findByCode(code.toUpperCase()).orElseThrow();
        ds.setEnabled(!ds.isEnabled());
        ds = dataSourceRepository.save(ds);
        return ResponseEntity.ok(new DataSourceDto(
                ds.getId(), ds.getCode(), ds.getName(), ds.getSourceType(), ds.getBaseUrl(),
                ds.isEnabled(), ds.getRateLimitRpm(), ds.getDailyQuota(), ds.getRequestsToday(),
                ds.getTotalRequests(), ds.getFailedRequests(), ds.isRequiresApiKey(),
                ds.isApiKeyConfigured(), ds.getLicensePolicy(), ds.getLastSyncAt()
        ));
    }

    @PostMapping("/api/admin/gke/jobs/global-discovery")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Start global automated discovery across all enabled data sources")
    public ResponseEntity<Map<String, Object>> startGlobalDiscovery(
            @RequestParam(name = "limitPerCategory", defaultValue = "2") int limitPerCategory) {
        IngestionSummary summary = ingestionService.startGlobalDiscoveryJob(Math.clamp(limitPerCategory, 1, 5));
        return ResponseEntity.ok(Map.of(
                "jobId", summary.jobId(),
                "status", summary.status(),
                "processedRecords", summary.processedRecords(),
                "importedRecords", summary.importedRecords(),
                "failedRecords", summary.failedRecords()
        ));
    }

    @PostMapping("/api/admin/gke/jobs/category-discovery")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Start category-specific online discovery")
    public ResponseEntity<Map<String, Object>> startCategoryDiscovery(@RequestBody CategoryDiscoveryRequest request) {
        int limit = request.limit() != null ? Math.clamp(request.limit(), 1, 10) : 4;
        IngestionSummary summary = ingestionService.startCategoryDiscoveryJob(
                request.categorySlug(),
                request.sourceCode(),
                limit
        );
        return ResponseEntity.ok(Map.of(
                "jobId", summary.jobId(),
                "status", summary.status(),
                "processedRecords", summary.processedRecords(),
                "importedRecords", summary.importedRecords(),
                "failedRecords", summary.failedRecords()
        ));
    }

    @PostMapping("/api/admin/gke/jobs/{jobId}/pause")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Pause an ingestion job")
    public ResponseEntity<IngestionJobDto> pauseJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(toJobDto(ingestionService.pauseJob(jobId)));
    }

    @PostMapping("/api/admin/gke/jobs/{jobId}/resume")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Resume a paused ingestion job")
    public ResponseEntity<IngestionJobDto> resumeJob(@PathVariable Long jobId) {
        return ResponseEntity.ok(toJobDto(ingestionService.resumeJob(jobId)));
    }

    @PostMapping("/api/admin/gke/jobs/{jobId}/retry")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Retry a failed or completed ingestion job")
    public ResponseEntity<Map<String, Object>> retryJob(@PathVariable Long jobId) {
        IngestionSummary summary = ingestionService.retryFailedJob(jobId);
        return ResponseEntity.ok(Map.of("jobId", summary.jobId(), "importedRecords", summary.importedRecords()));
    }

    @PostMapping("/api/admin/gke/entities/{id}/rebuild-attributes")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Rebuild structured game attributes for an entity and sync to playable candidates")
    public ResponseEntity<KnowledgeEntitySummaryDto> rebuildAttributes(@PathVariable Long id) {
        return ResponseEntity.ok(toSummaryDto(ingestionService.rebuildEntityAttributes(id)));
    }

    @PostMapping("/api/admin/gke/entities/{id}/expand-related")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Follow entity relationships to discover and import related entities")
    public ResponseEntity<Map<String, Object>> expandRelated(@PathVariable Long id) {
        IngestionSummary summary = ingestionService.expandRelatedEntities(id);
        return ResponseEntity.ok(Map.of(
                "jobId", summary.jobId(),
                "importedRecords", summary.importedRecords(),
                "entities", summary.ingestedEntities().stream().map(this::toSummaryDto).toList()
        ));
    }

    @PostMapping("/api/admin/gke/duplicates/{id}/merge")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Confirm and merge a duplicate entity pair")
    public ResponseEntity<KnowledgeEntitySummaryDto> mergeDuplicate(@PathVariable Long id) {
        return ResponseEntity.ok(toSummaryDto(ingestionService.mergeConfirmedDuplicate(id)));
    }

    @PostMapping("/api/admin/gke/quality-report")
    @PreAuthorize("hasAuthority('ROLE_ADMIN')")
    @Operation(summary = "Run data quality checks and generate a new DataQualityReport")
    public ResponseEntity<DataQualityReportDto> generateQualityReport() {
        DataQualityReport r = ingestionService.generateDataQualityReport();
        return ResponseEntity.ok(new DataQualityReportDto(
                r.getId(), r.getTotalEntities(), r.getVerifiedEntities(), r.getEnrichedEntities(),
                r.getNeedsReviewEntities(), r.getDuplicateSuspectsCount(), r.getConflictingAttributesCount(),
                r.getBrokenImagesCount(), r.getIncompleteAttributesCount(), r.getAverageQualityScore(), r.getGeneratedAt()
        ));
    }

    private KnowledgeEntitySummaryDto toSummaryDto(KnowledgeEntity e) {
        return new KnowledgeEntitySummaryDto(
                e.getId(),
                e.getCanonicalSlug(),
                e.getPrimaryName(),
                e.getCategory().getSlug(),
                e.getCategory().getName(),
                e.getSubcategory() != null ? e.getSubcategory().getName() : null,
                e.getCandidate() != null ? e.getCandidate().getId() : null,
                e.getShortDescription(),
                e.getInceptionOrBirthDate(),
                e.getNationalityOrOrigin(),
                e.getOccupationOrType(),
                e.getAssociatedFranchise(),
                e.getPrimaryImageUrl(),
                e.getQualityStatus(),
                e.getDataQualityScore(),
                e.getLastVerifiedAt()
        );
    }

    private IngestionJobDto toJobDto(IngestionJob j) {
        return new IngestionJobDto(
                j.getId(), j.getJobType(), j.getSourceCode(), j.getTargetCategorySlug(),
                j.getQueryText(), j.getStatus(), j.getTotalRecords(), j.getProcessedRecords(),
                j.getImportedRecords(), j.getSkippedRecords(), j.getFailedRecords(),
                j.getCursorToken(), j.getStartedAt(), j.getCompletedAt()
        );
    }
}
