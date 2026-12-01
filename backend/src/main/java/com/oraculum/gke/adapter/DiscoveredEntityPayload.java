package com.oraculum.gke.adapter;

import java.util.List;
import java.util.Map;

public record DiscoveredEntityPayload(
        String sourceCode,
        String externalId,
        String sourceUrl,
        String primaryName,
        List<String> aliases,
        String shortDescription,
        String detailedDescription,
        String categorySlugHint,
        String subcategorySlugHint,
        String inceptionOrBirthDate,
        String dissolutionOrDeathDate,
        String nationalityOrOrigin,
        String occupationOrType,
        String associatedFranchise,
        Map<String, List<String>> properties,
        List<RelatedEntityRef> relationships,
        LicensedImagePayload licensedImage,
        String licenseInfo,
        String attributionText
) {
    public record RelatedEntityRef(
            String targetExternalId,
            String targetName,
            String relationType
    ) {}

    public record LicensedImagePayload(
            String originalUrl,
            String thumbnailUrl,
            String sourceCode,
            String creatorName,
            String licenseType,
            String attributionText,
            Integer width,
            Integer height,
            String usagePermissionStatus
    ) {}
}
