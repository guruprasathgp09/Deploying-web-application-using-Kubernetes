package com.oraculum.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.dto.CatalogDtos.*;
import com.oraculum.exception.BadRequestException;
import com.oraculum.exception.DuplicateSubmissionException;
import com.oraculum.exception.ResourceNotFoundException;
import com.oraculum.model.*;
import com.oraculum.repository.*;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;

@Service
@RequiredArgsConstructor
public class CatalogService {

    private final CategoryRepository categoryRepository;
    private final CandidateRepository candidateRepository;
    private final AttributeRepository attributeRepository;
    private final QuestionRepository questionRepository;
    private final GameSessionRepository sessionRepository;
    private final GameAnswerRepository answerRepository;
    private final GuessRepository guessRepository;
    private final CandidateSubmissionRepository submissionRepository;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public List<CategoryDto> getActiveCategories() {
        List<Category> categories = categoryRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc();
        return categories.stream()
                .map(c -> new CategoryDto(
                        c.getId(),
                        c.getSlug(),
                        c.getName(),
                        c.getDescription(),
                        c.getIconName(),
                        c.isCustom(),
                        c.getDisplayOrder(),
                        candidateRepository.countByCategoryIdAndVerifiedTrue(c.getId())
                ))
                .toList();
    }

    @Transactional
    public CategoryDto createCustomCategory(CreateCategoryRequest request) {
        String cleanName = request.name().trim();
        String slug = toSlug(cleanName);
        if (categoryRepository.existsBySlug(slug) || categoryRepository.existsByNameIgnoreCase(cleanName)) {
            throw new DuplicateSubmissionException("A category with name '" + cleanName + "' already exists.");
        }

        Category category = Category.builder()
                .name(cleanName)
                .slug(slug)
                .description(request.description().trim())
                .iconName(request.iconName() != null && !request.iconName().isBlank() ? request.iconName().trim() : "Sparkles")
                .isCustom(true)
                .displayOrder(50)
                .active(true)
                .build();
        category = categoryRepository.save(category);

        return new CategoryDto(
                category.getId(),
                category.getSlug(),
                category.getName(),
                category.getDescription(),
                category.getIconName(),
                category.isCustom(),
                category.getDisplayOrder(),
                0L
        );
    }

    @Transactional(readOnly = true)
    public List<CandidateSummaryDto> searchCandidates(String query, Long categoryId, int limit) {
        int safeLimit = Math.clamp(limit, 1, 50);
        String q = (query == null) ? "" : query.trim();
        List<Candidate> results;
        if (categoryId != null && categoryId > 0) {
            results = candidateRepository.searchByCategoryAndKeyword(categoryId, q, PageRequest.of(0, safeLimit));
        } else {
            results = candidateRepository.searchByKeyword(q, PageRequest.of(0, safeLimit));
        }
        return results.stream().map(this::toSummaryDto).toList();
    }

    @Transactional
    public Map<String, Object> submitPublicCandidate(CreateCandidateRequest request) {
        String cleanName = request.name().trim();
        validateImageUrl(request.imageUrl());

        if (candidateRepository.existsByNameIgnoreCase(cleanName)) {
            throw new DuplicateSubmissionException("Candidate '" + cleanName + "' already exists in the verified knowledge base.");
        }
        if (submissionRepository.existsByNameIgnoreCaseAndStatus(cleanName, ModerationStatus.PENDING)) {
            throw new DuplicateSubmissionException("A submission for '" + cleanName + "' is already pending moderation.");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.categoryId()));

        Map<String, Double> mergedAttributes = new LinkedHashMap<>();
        GameSession session = null;
        if (request.sessionId() != null && !request.sessionId().isBlank()) {
            session = sessionRepository.findById(request.sessionId()).orElse(null);
            if (session != null) {
                List<GameAnswer> sessionAnswers = answerRepository.findBySessionIdOrderByStepNumberAsc(session.getId());
                for (GameAnswer ans : sessionAnswers) {
                    mergedAttributes.put(ans.getAttribute().getCode(), ans.getAnswerWeight());
                }
            }
        }

        if (request.attributes() != null) {
            for (Map.Entry<String, Double> entry : request.attributes().entrySet()) {
                if (entry.getKey() != null && entry.getValue() != null) {
                    mergedAttributes.put(entry.getKey(), Math.clamp(entry.getValue(), 0.0, 1.0));
                }
            }
        }

        String attributesJson;
        try {
            attributesJson = objectMapper.writeValueAsString(mergedAttributes);
        } catch (Exception e) {
            attributesJson = "{}";
        }

        String defaultImg = "https://api.dicebear.com/9.x/bottts-neutral/svg?seed=" + cleanName.replaceAll("\\s+", "");
        CandidateSubmission submission = CandidateSubmission.builder()
                .submittedBySession(session)
                .name(cleanName)
                .category(category)
                .description(request.description().trim())
                .imageUrl(request.imageUrl() != null && !request.imageUrl().isBlank() ? request.imageUrl().trim() : defaultImg)
                .proposedAttributesJson(attributesJson)
                .status(ModerationStatus.PENDING)
                .build();

        submission = submissionRepository.save(submission);

        return Map.of(
                "submissionId", submission.getId(),
                "name", submission.getName(),
                "category", category.getName(),
                "status", submission.getStatus().name(),
                "message", "Candidate submitted successfully and queued for admin moderation."
        );
    }

    @Transactional(readOnly = true)
    public List<AttributeDto> listPublicAttributes() {
        List<Question> questions = questionRepository.findAllActiveWithAttribute();
        return questions.stream()
                .map(q -> new AttributeDto(
                        q.getAttribute().getId(),
                        q.getAttribute().getCode(),
                        q.getAttribute().getName(),
                        q.getAttribute().getCategoryHint(),
                        q.getAttribute().getWeight(),
                        q.getId(),
                        q.getQuestionText()
                ))
                .toList();
    }

    @Transactional(readOnly = true)
    public PublicStatsDto getPublicStatistics() {
        long totalSessions = sessionRepository.count();
        long gamesWon = sessionRepository.countByStatus(SessionStatus.WON);
        long gamesLost = sessionRepository.countByStatus(SessionStatus.LOST);
        long completedGames = gamesWon + gamesLost;

        long correctGuesses = guessRepository.countByIsCorrectTrue();
        long evaluatedGuesses = guessRepository.countByIsCorrectIsNotNull();

        double accuracyRate;
        if (completedGames > 0) {
            accuracyRate = Math.round(((double) gamesWon / completedGames) * 1000.0) / 10.0;
        } else if (evaluatedGuesses > 0) {
            accuracyRate = Math.round(((double) correctGuesses / evaluatedGuesses) * 1000.0) / 10.0;
        } else {
            accuracyRate = 0.0;
        }

        long totalVerifiedCandidates = candidateRepository.countByVerifiedTrue();
        long totalCategories = categoryRepository.count();
        long totalAttributes = attributeRepository.count();

        List<Guess> allGuesses = guessRepository.findAll();
        double avgQuestions = allGuesses.isEmpty()
                ? 0.0
                : Math.round(allGuesses.stream().mapToInt(Guess::getQuestionNumber).average().orElse(0.0) * 10.0) / 10.0;

        List<CandidateSummaryDto> topCandidates = candidateRepository
                .findTop10ByOrderByTimesGuessedDescPopularityScoreDesc()
                .stream()
                .map(this::toSummaryDto)
                .toList();

        return new PublicStatsDto(
                totalSessions,
                gamesWon,
                gamesLost,
                accuracyRate,
                totalVerifiedCandidates,
                totalCategories,
                totalAttributes,
                avgQuestions,
                topCandidates
        );
    }

    public CandidateSummaryDto toSummaryDto(Candidate c) {
        return new CandidateSummaryDto(
                c.getId(),
                c.getName(),
                c.getSlug(),
                c.getCategory().getId(),
                c.getCategory().getName(),
                c.getCategory().getSlug(),
                c.getDescription(),
                c.getImageUrl(),
                c.getPopularityScore(),
                c.getTimesGuessed(),
                c.getTimesCorrect(),
                c.isVerified()
        );
    }

    public static String toSlug(String input) {
        if (input == null) return "item-" + System.currentTimeMillis();
        String slug = input.trim().toLowerCase()
                .replaceAll("[^a-z0-9\\s-]", "")
                .replaceAll("\\s+", "-")
                .replaceAll("-+", "-");
        return slug.isEmpty() ? "item-" + System.currentTimeMillis() : slug;
    }

    private void validateImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;
        String trimmed = imageUrl.trim().toLowerCase();
        if (!(trimmed.startsWith("https://") || trimmed.startsWith("http://") || trimmed.startsWith("/"))) {
            throw new BadRequestException("Image URL must start with http://, https://, or /.");
        }
    }
}
