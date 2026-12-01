package com.oraculum.dto;

import com.oraculum.model.ModerationStatus;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class AdminDtos {

    public record LoginRequest(
            @NotBlank(message = "Username is required")
            String username,
            @NotBlank(message = "Password is required")
            String password
    ) {}

    public record AuthResponse(
            String token,
            String username,
            String role,
            long expiresInMs
    ) {}

    public record SubmissionDto(
            Long id,
            String sessionId,
            String name,
            Long categoryId,
            String categoryName,
            String description,
            String imageUrl,
            Map<String, Double> proposedAttributes,
            ModerationStatus status,
            String adminNotes,
            Instant createdAt,
            Instant reviewedAt
    ) {}

    public record ReviewSubmissionRequest(
            @Size(max = 500)
            String adminNotes,
            Double popularityScore
    ) {}

    public record QuestionAnalyticsDto(
            Long questionId,
            Long attributeId,
            String attributeCode,
            String attributeName,
            String questionText,
            double weight,
            long timesAsked,
            boolean active
    ) {}

    public record LowConfidenceGuessDto(
            Long guessId,
            String sessionId,
            Long candidateId,
            String candidateName,
            String categoryName,
            double confidence,
            int questionNumber,
            Boolean isCorrect,
            Instant createdAt
    ) {}

    public record CsvImportRequest(
            @NotBlank(message = "CSV content is required")
            String csvContent
    ) {}

    public record CsvImportResponse(
            int processedRows,
            int createdCandidates,
            int updatedCandidates,
            int updatedAttributes,
            List<String> warnings
    ) {}

    public record AdminDashboardDto(
            CatalogDtos.PublicStatsDto publicStats,
            long pendingSubmissionsCount,
            long pendingFeedbackCount,
            long activeSessionsCount,
            List<QuestionAnalyticsDto> topQuestions,
            List<LowConfidenceGuessDto> lowConfidenceGuesses,
            List<SubmissionDto> recentSubmissions
    ) {}
}
