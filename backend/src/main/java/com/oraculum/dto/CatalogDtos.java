package com.oraculum.dto;

import jakarta.validation.constraints.*;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class CatalogDtos {

    public record CategoryDto(
            Long id,
            String slug,
            String name,
            String description,
            String iconName,
            boolean isCustom,
            int displayOrder,
            long candidateCount
    ) {}

    public record CreateCategoryRequest(
            @NotBlank(message = "Category name is required")
            @Size(min = 2, max = 100)
            String name,

            @NotBlank(message = "Category description is required")
            @Size(min = 5, max = 500)
            String description,

            @Size(max = 64)
            String iconName
    ) {}

    public record AttributeValueDto(
            Long attributeId,
            String attributeCode,
            String attributeName,
            double value,
            double confidence
    ) {}

    public record CandidateSummaryDto(
            Long id,
            String name,
            String slug,
            Long categoryId,
            String categoryName,
            String categorySlug,
            String description,
            String imageUrl,
            double popularityScore,
            long timesGuessed,
            long timesCorrect,
            boolean verified
    ) {}

    public record CandidateDetailDto(
            Long id,
            String name,
            String slug,
            Long categoryId,
            String categoryName,
            String categorySlug,
            String description,
            String imageUrl,
            double popularityScore,
            long timesGuessed,
            long timesCorrect,
            boolean verified,
            List<AttributeValueDto> attributes,
            Instant createdAt
    ) {}

    public record CreateCandidateRequest(
            @NotBlank(message = "Name is required")
            @Size(min = 2, max = 150)
            String name,

            @NotNull(message = "Category ID is required")
            Long categoryId,

            @NotBlank(message = "Description is required")
            @Size(min = 10, max = 1000)
            String description,

            @Size(max = 500)
            String imageUrl,

            Double popularityScore,

            String sessionId,

            Map<String, Double> attributes
    ) {}

    public record AttributeDto(
            Long id,
            String code,
            String name,
            String categoryHint,
            double weight,
            Long questionId,
            String questionText
    ) {}

    public record CreateAttributeRequest(
            @NotBlank(message = "Attribute code is required")
            @Size(min = 2, max = 80)
            @Pattern(regexp = "^[a-z0-9_]+$", message = "Code must be lowercase alphanumeric with underscores")
            String code,

            @NotBlank(message = "Attribute name is required")
            @Size(min = 2, max = 150)
            String name,

            @NotBlank(message = "Question text is required")
            @Size(min = 10, max = 400)
            String questionText,

            @DecimalMin("0.5")
            @DecimalMax("3.0")
            Double weight
    ) {}

    public record PublicStatsDto(
            long totalGamesPlayed,
            long gamesWon,
            long gamesLost,
            double accuracyRate,
            long totalVerifiedCandidates,
            long totalCategories,
            long totalAttributes,
            double averageQuestionsToGuess,
            List<CandidateSummaryDto> mostGuessedCandidates
    ) {}
}
