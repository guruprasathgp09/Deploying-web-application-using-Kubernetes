package com.oraculum.dto;

import com.oraculum.model.AnswerType;
import com.oraculum.model.SessionStatus;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.time.Instant;
import java.util.List;
import java.util.Map;

public class GameDtos {

    public record StartGameRequest(
            Long categoryId,
            String categorySlug
    ) {}

    public record AnswerRequest(
            @NotNull(message = "questionId is required")
            Long questionId,

            @NotNull(message = "answerType is required")
            AnswerType answerType
    ) {}

    public record ConfirmGuessRequest(
            Long candidateId,
            Integer rating,
            @Size(max = 500)
            String comment
    ) {}

    public record RejectGuessRequest(
            Long rejectedCandidateId
    ) {}

    public record LearnFeedbackRequest(
            Long existingCandidateId,
            @Size(max = 150)
            String newCandidateName,
            Long categoryId,
            @Size(max = 1000)
            String description,
            @Size(max = 500)
            String imageUrl,
            Map<String, Double> customAttributes,
            @Size(max = 500)
            String comment
    ) {}

    public record QuestionDto(
            Long questionId,
            Long attributeId,
            String attributeCode,
            String attributeName,
            String questionText,
            double informationGain,
            double entropy,
            int stepNumber,
            int maxQuestions
    ) {}

    public record CandidatePredictionDto(
            Long id,
            String name,
            String slug,
            String categoryName,
            String categorySlug,
            String description,
            String imageUrl,
            double probability,
            double popularityScore
    ) {}

    public record AnswerHistoryDto(
            int stepNumber,
            Long questionId,
            String attributeCode,
            String questionText,
            AnswerType answerType,
            double answerWeight
    ) {}

    public record GameStateResponse(
            String sessionId,
            SessionStatus status,
            String categorySlug,
            String categoryName,
            int questionCount,
            int maxQuestions,
            int remainingCandidatesCount,
            double entropy,
            boolean readyToGuess,
            boolean fallbackRequired,
            String guessTier,
            QuestionDto nextQuestion,
            CandidatePredictionDto topPrediction,
            List<CandidatePredictionDto> topContenders,
            List<AnswerHistoryDto> answerHistory,
            Instant expiresAt
    ) {}
}
