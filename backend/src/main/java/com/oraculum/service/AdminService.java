package com.oraculum.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.dto.AdminDtos.*;
import com.oraculum.dto.CatalogDtos.*;
import com.oraculum.exception.BadRequestException;
import com.oraculum.exception.DuplicateSubmissionException;
import com.oraculum.exception.ResourceNotFoundException;
import com.oraculum.model.*;
import com.oraculum.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class AdminService {

    private final CandidateRepository candidateRepository;
    private final CategoryRepository categoryRepository;
    private final AttributeRepository attributeRepository;
    private final CandidateAttributeRepository candidateAttributeRepository;
    private final QuestionRepository questionRepository;
    private final CandidateSubmissionRepository submissionRepository;
    private final UserFeedbackRepository feedbackRepository;
    private final GameSessionRepository sessionRepository;
    private final GuessRepository guessRepository;
    private final CatalogService catalogService;
    private final ObjectMapper objectMapper;

    @Transactional(readOnly = true)
    public AdminDashboardDto getDashboardOverview() {
        PublicStatsDto publicStats = catalogService.getPublicStatistics();
        long pendingSubmissions = submissionRepository.countByStatus(ModerationStatus.PENDING);
        long pendingFeedback = feedbackRepository.countByModerationStatus(ModerationStatus.PENDING);
        long activeSessions = sessionRepository.countByStatus(SessionStatus.IN_PROGRESS)
                + sessionRepository.countByStatus(SessionStatus.GUESSED_WAITING);

        List<QuestionAnalyticsDto> topQuestions = questionRepository.findTop15ByOrderByTimesAskedDesc()
                .stream()
                .map(q -> new QuestionAnalyticsDto(
                        q.getId(),
                        q.getAttribute().getId(),
                        q.getAttribute().getCode(),
                        q.getAttribute().getName(),
                        q.getQuestionText(),
                        q.getAttribute().getWeight(),
                        q.getTimesAsked(),
                        q.isActive()
                ))
                .toList();

        List<LowConfidenceGuessDto> lowConfidence = guessRepository.findLowConfidenceGuesses(0.80)
                .stream()
                .limit(20)
                .map(g -> new LowConfidenceGuessDto(
                        g.getId(),
                        g.getSession().getId(),
                        g.getCandidate().getId(),
                        g.getCandidate().getName(),
                        g.getCandidate().getCategory().getName(),
                        Math.round(g.getConfidence() * 10000.0) / 10000.0,
                        g.getQuestionNumber(),
                        g.getIsCorrect(),
                        g.getCreatedAt()
                ))
                .toList();

        List<SubmissionDto> recentSubmissions = submissionRepository.findAllFilterByStatus(null)
                .stream()
                .limit(15)
                .map(this::toSubmissionDto)
                .toList();

        return new AdminDashboardDto(
                publicStats,
                pendingSubmissions,
                pendingFeedback,
                activeSessions,
                topQuestions,
                lowConfidence,
                recentSubmissions
        );
    }

    @Transactional(readOnly = true)
    public List<CandidateSummaryDto> listAllCandidates() {
        return candidateRepository.findAll().stream()
                .sorted(Comparator.comparing(Candidate::getPopularityScore).reversed()
                        .thenComparing(Candidate::getName))
                .map(catalogService::toSummaryDto)
                .toList();
    }

    @Transactional(readOnly = true)
    public CandidateDetailDto getCandidateDetail(Long id) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + id));
        List<CandidateAttribute> caList = candidateAttributeRepository.findByCandidateIdWithAttribute(id);
        List<AttributeValueDto> attrDtos = caList.stream()
                .map(ca -> new AttributeValueDto(
                        ca.getAttribute().getId(),
                        ca.getAttribute().getCode(),
                        ca.getAttribute().getName(),
                        ca.getAttributeValue(),
                        ca.getConfidence()
                ))
                .sorted(Comparator.comparing(AttributeValueDto::attributeCode))
                .toList();

        return new CandidateDetailDto(
                candidate.getId(),
                candidate.getName(),
                candidate.getSlug(),
                candidate.getCategory().getId(),
                candidate.getCategory().getName(),
                candidate.getCategory().getSlug(),
                candidate.getDescription(),
                candidate.getImageUrl(),
                candidate.getPopularityScore(),
                candidate.getTimesGuessed(),
                candidate.getTimesCorrect(),
                candidate.isVerified(),
                attrDtos,
                candidate.getCreatedAt()
        );
    }

    @Transactional
    public CandidateDetailDto createVerifiedCandidate(CreateCandidateRequest request) {
        String cleanName = request.name().trim();
        String slug = CatalogService.toSlug(cleanName);
        if (candidateRepository.existsBySlug(slug)) {
            throw new DuplicateSubmissionException("A candidate with slug '" + slug + "' already exists.");
        }

        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        String defaultImg = "https://api.dicebear.com/9.x/bottts-neutral/svg?seed=" + cleanName.replaceAll("\\s+", "");
        Candidate candidate = Candidate.builder()
                .name(cleanName)
                .slug(slug)
                .category(category)
                .description(request.description().trim())
                .imageUrl(request.imageUrl() != null && !request.imageUrl().isBlank() ? request.imageUrl().trim() : defaultImg)
                .popularityScore(request.popularityScore() != null ? Math.clamp(request.popularityScore(), 1.0, 500.0) : 70.0)
                .verified(true)
                .build();

        candidate = candidateRepository.save(candidate);
        applyCandidateAttributes(candidate, request.attributes());
        return getCandidateDetail(candidate.getId());
    }

    @Transactional
    public CandidateDetailDto updateCandidate(Long id, CreateCandidateRequest request) {
        Candidate candidate = candidateRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + id));
        Category category = categoryRepository.findById(request.categoryId())
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categoryId()));

        candidate.setName(request.name().trim());
        candidate.setCategory(category);
        candidate.setDescription(request.description().trim());
        if (request.imageUrl() != null && !request.imageUrl().isBlank()) {
            candidate.setImageUrl(request.imageUrl().trim());
        }
        if (request.popularityScore() != null) {
            candidate.setPopularityScore(Math.clamp(request.popularityScore(), 1.0, 500.0));
        }
        candidateRepository.save(candidate);

        if (request.attributes() != null && !request.attributes().isEmpty()) {
            applyCandidateAttributes(candidate, request.attributes());
        }

        return getCandidateDetail(candidate.getId());
    }

    @Transactional
    public void deleteCandidate(Long id) {
        if (!candidateRepository.existsById(id)) {
            throw new ResourceNotFoundException("Candidate not found: " + id);
        }
        candidateRepository.deleteById(id);
    }

    @Transactional
    public CsvImportResponse importCandidatesCsv(String csvContent) {
        if (csvContent == null || csvContent.isBlank()) {
            throw new BadRequestException("CSV content cannot be empty.");
        }

        String[] lines = csvContent.split("\\r?\\n");
        if (lines.length < 2) {
            throw new BadRequestException("CSV must include a header row and at least one data row.");
        }

        String[] headers = parseCsvLine(lines[0]);
        Map<String, Category> categoryBySlug = categoryRepository.findAll().stream()
                .collect(Collectors.toMap(c -> c.getSlug().toLowerCase(), c -> c, (a, b) -> a));
        Map<String, Attribute> attributeByCode = attributeRepository.findAll().stream()
                .collect(Collectors.toMap(a -> a.getCode().toLowerCase(), a -> a, (a, b) -> a));

        int processed = 0;
        int created = 0;
        int updated = 0;
        int attrCount = 0;
        List<String> warnings = new ArrayList<>();

        for (int i = 1; i < lines.length; i++) {
            String line = lines[i].trim();
            if (line.isEmpty()) continue;

            String[] cols = parseCsvLine(line);
            if (cols.length < 3) {
                warnings.add("Row " + (i + 1) + " skipped: expected at least name, category_slug, description.");
                continue;
            }

            processed++;
            String name = cols[0].trim();
            String catSlug = cols[1].trim().toLowerCase();
            String description = cols[2].trim();
            String imageUrl = cols.length > 3 && !cols[3].isBlank()
                    ? cols[3].trim()
                    : "https://api.dicebear.com/9.x/bottts-neutral/svg?seed=" + name.replaceAll("\\s+", "");
            double popularity = 75.0;
            if (cols.length > 4 && !cols[4].isBlank()) {
                try {
                    popularity = Double.parseDouble(cols[4].trim());
                } catch (NumberFormatException ignored) {}
            }

            Category category = categoryBySlug.getOrDefault(catSlug, categoryBySlug.values().stream().findFirst().orElse(null));
            if (category == null) {
                warnings.add("Row " + (i + 1) + " skipped: no categories exist.");
                continue;
            }

            String slug = CatalogService.toSlug(name);
            Optional<Candidate> existingOpt = candidateRepository.findBySlug(slug);
            Candidate candidate;
            if (existingOpt.isPresent()) {
                candidate = existingOpt.get();
                candidate.setName(name);
                candidate.setCategory(category);
                candidate.setDescription(description);
                candidate.setImageUrl(imageUrl);
                candidate.setPopularityScore(popularity);
                candidate = candidateRepository.save(candidate);
                updated++;
            } else {
                candidate = Candidate.builder()
                        .name(name)
                        .slug(slug)
                        .category(category)
                        .description(description)
                        .imageUrl(imageUrl)
                        .popularityScore(popularity)
                        .verified(true)
                        .build();
                candidate = candidateRepository.save(candidate);
                created++;
            }

            Map<String, Double> rowAttrs = new HashMap<>();
            // Support key=value pairs in column 5 OR named attribute columns
            if (cols.length > 5 && headers.length > 5 && "attributes".equalsIgnoreCase(headers[5].trim())) {
                String[] pairs = cols[5].split(";");
                for (String pair : pairs) {
                    String[] kv = pair.split("=");
                    if (kv.length == 2) {
                        try {
                            rowAttrs.put(kv[0].trim().toLowerCase(), Double.parseDouble(kv[1].trim()));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            } else {
                for (int c = 5; c < Math.min(cols.length, headers.length); c++) {
                    String attrCode = headers[c].trim().toLowerCase();
                    if (attributeByCode.containsKey(attrCode) && !cols[c].isBlank()) {
                        try {
                            rowAttrs.put(attrCode, Double.parseDouble(cols[c].trim()));
                        } catch (NumberFormatException ignored) {}
                    }
                }
            }

            if (!rowAttrs.isEmpty()) {
                attrCount += applyCandidateAttributes(candidate, rowAttrs);
            }
        }

        return new CsvImportResponse(processed, created, updated, attrCount, warnings);
    }

    @Transactional(readOnly = true)
    public List<AttributeDto> listAllAttributes() {
        List<Attribute> attrs = attributeRepository.findAll();
        Map<Long, Question> questionByAttr = questionRepository.findAll().stream()
                .collect(Collectors.toMap(q -> q.getAttribute().getId(), q -> q, (a, b) -> a));

        return attrs.stream()
                .map(a -> {
                    Question q = questionByAttr.get(a.getId());
                    return new AttributeDto(
                            a.getId(),
                            a.getCode(),
                            a.getName(),
                            a.getCategoryHint(),
                            a.getWeight(),
                            q != null ? q.getId() : null,
                            q != null ? q.getQuestionText() : ""
                    );
                })
                .toList();
    }

    @Transactional
    public AttributeDto createAttributeWithQuestion(CreateAttributeRequest request) {
        String code = request.code().trim().toLowerCase();
        if (attributeRepository.existsByCode(code)) {
            throw new DuplicateSubmissionException("Attribute with code '" + code + "' already exists.");
        }

        double weight = request.weight() != null ? request.weight() : 1.5;
        Attribute attr = Attribute.builder()
                .code(code)
                .name(request.name().trim())
                .weight(weight)
                .build();
        attr = attributeRepository.save(attr);

        Question question = Question.builder()
                .attribute(attr)
                .questionText(request.questionText().trim())
                .priorityWeight(weight)
                .active(true)
                .build();
        question = questionRepository.save(question);

        return new AttributeDto(
                attr.getId(),
                attr.getCode(),
                attr.getName(),
                attr.getCategoryHint(),
                attr.getWeight(),
                question.getId(),
                question.getQuestionText()
        );
    }

    @Transactional
    public AttributeDto updateAttributeWithQuestion(Long id, CreateAttributeRequest request) {
        Attribute attr = attributeRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Attribute not found: " + id));
        attr.setName(request.name().trim());
        if (request.weight() != null) {
            attr.setWeight(request.weight());
        }
        attr = attributeRepository.save(attr);

        Question question = questionRepository.findByAttributeId(id)
                .orElseGet(() -> Question.builder().attribute(getAttrRef(id)).active(true).build());
        question.setQuestionText(request.questionText().trim());
        if (request.weight() != null) {
            question.setPriorityWeight(request.weight());
        }
        question = questionRepository.save(question);

        return new AttributeDto(
                attr.getId(),
                attr.getCode(),
                attr.getName(),
                attr.getCategoryHint(),
                attr.getWeight(),
                question.getId(),
                question.getQuestionText()
        );
    }

    @Transactional
    public void deleteAttribute(Long id) {
        if (!attributeRepository.existsById(id)) {
            throw new ResourceNotFoundException("Attribute not found: " + id);
        }
        attributeRepository.deleteById(id);
    }

    @Transactional(readOnly = true)
    public List<SubmissionDto> listSubmissions(ModerationStatus status) {
        return submissionRepository.findAllFilterByStatus(status).stream()
                .map(this::toSubmissionDto)
                .toList();
    }

    @Transactional
    public CandidateDetailDto approveSubmission(Long submissionId, ReviewSubmissionRequest reviewRequest) {
        CandidateSubmission sub = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));

        if (sub.getStatus() == ModerationStatus.APPROVED) {
            throw new BadRequestException("Submission has already been approved.");
        }

        String slug = CatalogService.toSlug(sub.getName());
        Candidate candidate = candidateRepository.findBySlug(slug).orElseGet(() -> Candidate.builder()
                .name(sub.getName())
                .slug(slug)
                .category(sub.getCategory())
                .description(sub.getDescription())
                .imageUrl(sub.getImageUrl())
                .popularityScore(reviewRequest != null && reviewRequest.popularityScore() != null
                        ? reviewRequest.popularityScore()
                        : 65.0)
                .verified(true)
                .build());

        candidate.setVerified(true);
        candidate = candidateRepository.save(candidate);

        Map<String, Double> proposedAttrs = parseAttributesJson(sub.getProposedAttributesJson());
        applyCandidateAttributes(candidate, proposedAttrs);

        sub.setStatus(ModerationStatus.APPROVED);
        sub.setAdminNotes(reviewRequest != null ? reviewRequest.adminNotes() : "Approved by Admin");
        sub.setReviewedAt(Instant.now());
        submissionRepository.save(sub);

        return getCandidateDetail(candidate.getId());
    }

    @Transactional
    public SubmissionDto rejectSubmission(Long submissionId, ReviewSubmissionRequest reviewRequest) {
        CandidateSubmission sub = submissionRepository.findById(submissionId)
                .orElseThrow(() -> new ResourceNotFoundException("Submission not found: " + submissionId));
        sub.setStatus(ModerationStatus.REJECTED);
        sub.setAdminNotes(reviewRequest != null ? reviewRequest.adminNotes() : "Rejected by Admin");
        sub.setReviewedAt(Instant.now());
        sub = submissionRepository.save(sub);
        return toSubmissionDto(sub);
    }

    @Transactional
    public void deleteCategory(Long id) {
        Category cat = categoryRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + id));
        cat.setActive(false);
        categoryRepository.save(cat);
    }

    private int applyCandidateAttributes(Candidate candidate, Map<String, Double> attrValues) {
        List<Attribute> allAttributes = attributeRepository.findAll();
        Map<String, Double> inputMap = attrValues != null ? attrValues : Collections.emptyMap();
        int count = 0;

        for (Attribute attr : allAttributes) {
            Double explicitVal = inputMap.get(attr.getCode());
            double val = explicitVal != null ? Math.clamp(explicitVal, 0.0, 1.0) : 0.0;
            double conf = explicitVal != null ? 0.95 : 0.75;

            CandidateAttribute ca = candidateAttributeRepository
                    .findByCandidateIdAndAttributeId(candidate.getId(), attr.getId())
                    .orElseGet(() -> CandidateAttribute.builder()
                            .candidate(candidate)
                            .attribute(attr)
                            .sampleCount(1)
                            .build());
            if (explicitVal != null || ca.getId() == null) {
                ca.setAttributeValue(val);
                ca.setConfidence(conf);
                candidateAttributeRepository.save(ca);
                count++;
            }
        }
        return count;
    }

    private SubmissionDto toSubmissionDto(CandidateSubmission sub) {
        return new SubmissionDto(
                sub.getId(),
                sub.getSubmittedBySession() != null ? sub.getSubmittedBySession().getId() : null,
                sub.getName(),
                sub.getCategory().getId(),
                sub.getCategory().getName(),
                sub.getDescription(),
                sub.getImageUrl(),
                parseAttributesJson(sub.getProposedAttributesJson()),
                sub.getStatus(),
                sub.getAdminNotes(),
                sub.getCreatedAt(),
                sub.getReviewedAt()
        );
    }

    private Map<String, Double> parseAttributesJson(String json) {
        if (json == null || json.isBlank()) return Collections.emptyMap();
        try {
            return objectMapper.readValue(json, new TypeReference<Map<String, Double>>() {});
        } catch (Exception e) {
            return Collections.emptyMap();
        }
    }

    private Attribute getAttrRef(Long id) {
        return attributeRepository.findById(id).orElseThrow();
    }

    private String[] parseCsvLine(String line) {
        List<String> tokens = new ArrayList<>();
        StringBuilder sb = new StringBuilder();
        boolean inQuotes = false;
        for (int i = 0; i < line.length(); i++) {
            char ch = line.charAt(i);
            if (ch == '"') {
                inQuotes = !inQuotes;
            } else if (ch == ',' && !inQuotes) {
                tokens.add(sb.toString());
                sb.setLength(0);
            } else {
                sb.append(ch);
            }
        }
        tokens.add(sb.toString());
        return tokens.toArray(new String[0]);
    }
}
