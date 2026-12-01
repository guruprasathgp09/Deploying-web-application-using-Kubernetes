package com.oraculum.gke.dto;

import jakarta.validation.constraints.NotBlank;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class GkeDtos {

    public record DataSourceDto(
            Long id,
            String code,
            String name,
            String sourceType,
            String baseUrl,
            boolean enabled,
            int rateLimitRpm,
            int dailyQuota,
            long requestsToday,
            long totalRequests,
            long failedRequests,
            boolean requiresApiKey,
            boolean apiKeyConfigured,
            String licensePolicy,
            Instant lastSyncAt
    ) {}

    public record KnowledgeEntitySummaryDto(
            Long id,
            String canonicalSlug,
            String primaryName,
            String categorySlug,
            String categoryName,
            String subcategoryName,
            Long candidateId,
            String shortDescription,
            String inceptionOrBirthDate,
            String nationalityOrOrigin,
            String occupationOrType,
            String associatedFranchise,
            String primaryImageUrl,
            String qualityStatus,
            double dataQualityScore,
            Instant lastVerifiedAt
    ) {}

    public record EntityAttributeDetailDto(
            Long id,
            String attributeCode,
            String attributeName,
            String triStateValue,
            Double numericValue,
            double confidenceScore,
            String evidenceText,
            String sourceCode,
            String extractionMethod,
            String verificationStatus
    ) {}

    public record ExternalIdDto(
            String sourceCode,
            String externalId,
            String externalUrl
    ) {}

    public record ProvenanceDto(
            Long id,
            String fieldName,
            String fieldValue,
            String sourceCode,
            String sourceUrl,
            double confidence,
            boolean conflicting,
            Instant recordedAt
    ) {}

    public record ImageAssetDto(
            Long id,
            String originalUrl,
            String thumbnailUrl,
            String sourceCode,
            String creatorName,
            String licenseType,
            String attributionText,
            String usagePermissionStatus,
            boolean broken
    ) {}

    public record RelationshipDto(
            Long id,
            String targetExternalId,
            String targetName,
            String relationType,
            String sourceCode
    ) {}

    public record KnowledgeEntityDossierDto(
            KnowledgeEntitySummaryDto entity,
            List<String> aliases,
            List<ExternalIdDto> externalIdentifiers,
            List<EntityAttributeDetailDto> attributes,
            List<RelationshipDto> relationships,
            List<ProvenanceDto> provenanceTrail,
            List<ImageAssetDto> images
    ) {}

    public record IngestionJobDto(
            Long id,
            String jobType,
            String sourceCode,
            String targetCategorySlug,
            String queryText,
            String status,
            int totalRecords,
            int processedRecords,
            int importedRecords,
            int skippedRecords,
            int failedRecords,
            String cursorToken,
            Instant startedAt,
            Instant completedAt
    ) {}

    public record JobLogDto(
            Long id,
            Long jobId,
            String logLevel,
            String entityReference,
            String message,
            Instant createdAt
    ) {}

    public record DuplicateSuspectDto(
            Long id,
            Long entityAId,
            String entityAName,
            String entityACategory,
            Long entityBId,
            String entityBName,
            String entityBCategory,
            double similarityScore,
            String matchReason,
            String status
    ) {}

    public record VerificationQueueDto(
            Long id,
            Long entityId,
            String entityName,
            String issueType,
            String fieldOrAttribute,
            String detailsJson,
            String status,
            Instant createdAt
    ) {}

    public record DataQualityReportDto(
            Long id,
            long totalEntities,
            long verifiedEntities,
            long enrichedEntities,
            long needsReviewEntities,
            long duplicateSuspectsCount,
            long conflictingAttributesCount,
            long brokenImagesCount,
            long incompleteAttributesCount,
            double averageQualityScore,
            Instant generatedAt
    ) {}

    public record GkeAdminOverviewDto(
            long totalEntities,
            long totalCategories,
            long totalSubcategories,
            long totalAttributes,
            long totalImages,
            long verifiedRecords,
            long enrichedRecords,
            long pendingVerification,
            long failedImportsCount,
            long duplicateRecordsCount,
            long incompleteRecordsCount,
            long discoveryQueuePending,
            Map<String, Long> sourceEntityDistribution,
            List<DataSourceDto> dataSources,
            List<IngestionJobDto> recentJobs,
            List<JobLogDto> recentLogs,
            List<DuplicateSuspectDto> duplicates,
            List<VerificationQueueDto> verificationItems,
            DataQualityReportDto latestQualityReport
    ) {}

    public record OnlineDiscoveryRequest(
            @NotBlank(message = "Search query is required")
            String query,
            String categorySlug,
            String sourceCode,
            Integer limit,
            String sessionId
    ) {}

    public record CategoryDiscoveryRequest(
            String categorySlug,
            String sourceCode,
            Integer limit
    ) {}
}
