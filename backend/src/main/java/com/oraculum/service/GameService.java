package com.oraculum.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.config.PredictionProperties;
import com.oraculum.dto.GameDtos.*;
import com.oraculum.engine.BayesianPredictionEngine;
import com.oraculum.engine.BayesianPredictionEngine.*;
import com.oraculum.exception.BadRequestException;
import com.oraculum.exception.DuplicateSubmissionException;
import com.oraculum.exception.ResourceNotFoundException;
import com.oraculum.model.*;
import com.oraculum.repository.*;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.Duration;
import java.time.Instant;
import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class GameService {

    private final GameSessionRepository sessionRepository;
    private final GameAnswerRepository answerRepository;
    private final GuessRepository guessRepository;
    private final CategoryRepository categoryRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateAttributeRepository candidateAttributeRepository;
    private final QuestionRepository questionRepository;
    private final AttributeRepository attributeRepository;
    private final UserFeedbackRepository feedbackRepository;
    private final CandidateSubmissionRepository submissionRepository;
    private final BayesianPredictionEngine predictionEngine;
    private final PredictionProperties props;
    private final ObjectMapper objectMapper;

    private static class SessionInternalState {
        public Set<Long> rejectedCandidateIds = new HashSet<>();
        public int lastRejectStep = 0;
    }

    @Transactional
    public GameStateResponse startGame(StartGameRequest request, String clientIp) {
        Category category = null;
        if (request != null) {
            if (request.categoryId() != null && request.categoryId() > 0) {
                category = categoryRepository.findById(request.categoryId())
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found with ID: " + request.categoryId()));
            } else if (request.categorySlug() != null && !request.categorySlug().isBlank()
                    && !"all".equalsIgnoreCase(request.categorySlug())
                    && !"everything".equalsIgnoreCase(request.categorySlug())) {
                category = categoryRepository.findBySlug(request.categorySlug().trim().toLowerCase())
                        .orElseThrow(() -> new ResourceNotFoundException("Category not found: " + request.categorySlug()));
            }
        }

        String sessionId = UUID.randomUUID().toString();
        SessionInternalState internalState = new SessionInternalState();

        GameSession session = GameSession.builder()
                .id(sessionId)
                .category(category)
                .status(SessionStatus.IN_PROGRESS)
                .questionCount(0)
                .topConfidence(0.0)
                .rejectCount(0)
                .stateJson(serializeState(internalState))
                .clientIp(clientIp)
                .expiresAt(Instant.now().plus(Duration.ofMinutes(props.getSessionTtlMinutes())))
                .build();

        session = sessionRepository.save(session);
        return evaluateSessionAndBuildResponse(session, Collections.emptyList(), internalState, false);
    }

    @Transactional(readOnly = true)
    public GameStateResponse getGameState(String sessionId) {
        GameSession session = loadValidSession(sessionId);
        List<GameAnswer> answers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);
        SessionInternalState state = deserializeState(session.getStateJson());
        return evaluateSessionAndBuildResponse(session, answers, state, false);
    }

    @Transactional(readOnly = true)
    public QuestionDto getCurrentQuestion(String sessionId) {
        GameStateResponse state = getGameState(sessionId);
        return state.nextQuestion();
    }

    @Transactional
    public GameStateResponse submitAnswer(String sessionId, AnswerRequest request) {
        GameSession session = loadValidSession(sessionId);
        if (session.getStatus() == SessionStatus.WON || session.getStatus() == SessionStatus.LOST) {
            throw new BadRequestException("This game session has already concluded.");
        }

        Question question = questionRepository.findById(request.questionId())
                .orElseThrow(() -> new ResourceNotFoundException("Question not found with ID: " + request.questionId()));

        Long attributeId = question.getAttribute().getId();
        if (answerRepository.existsBySessionIdAndAttributeId(sessionId, attributeId)) {
            throw new DuplicateSubmissionException("Question for attribute '" + question.getAttribute().getCode() + "' has already been answered in this session.");
        }

        int nextStep = session.getQuestionCount() + 1;
        GameAnswer gameAnswer = GameAnswer.builder()
                .session(session)
                .question(question)
                .attribute(question.getAttribute())
                .answerType(request.answerType())
                .answerWeight(request.answerType().getWeight())
                .stepNumber(nextStep)
                .build();
        answerRepository.save(gameAnswer);

        question.setTimesAsked(question.getTimesAsked() + 1);
        questionRepository.save(question);

        session.setQuestionCount(nextStep);
        if (session.getStatus() == SessionStatus.GUESSED_WAITING) {
            session.setStatus(SessionStatus.IN_PROGRESS);
        }

        List<GameAnswer> allAnswers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);
        SessionInternalState internalState = deserializeState(session.getStateJson());

        return evaluateSessionAndBuildResponse(session, allAnswers, internalState, true);
    }

    @Transactional
    public GameStateResponse undoLastAnswer(String sessionId) {
        GameSession session = loadValidSession(sessionId);
        Optional<GameAnswer> lastAnsOpt = answerRepository.findFirstBySessionIdOrderByStepNumberDesc(sessionId);
        if (lastAnsOpt.isPresent()) {
            answerRepository.delete(lastAnsOpt.get());
            answerRepository.flush();
            session.setQuestionCount(Math.max(0, session.getQuestionCount() - 1));
            session.setStatus(SessionStatus.IN_PROGRESS);
            sessionRepository.save(session);
        }
        List<GameAnswer> remainingAnswers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);
        SessionInternalState internalState = deserializeState(session.getStateJson());
        return evaluateSessionAndBuildResponse(session, remainingAnswers, internalState, false);
    }

    @Transactional
    public GameStateResponse confirmGuess(String sessionId, ConfirmGuessRequest request) {
        GameSession session = loadValidSession(sessionId);
        Candidate guessedCandidate = session.getTopCandidate();
        if (request != null && request.candidateId() != null) {
            guessedCandidate = candidateRepository.findById(request.candidateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + request.candidateId()));
        }
        if (guessedCandidate == null) {
            throw new BadRequestException("No active candidate guess to confirm for this session.");
        }

        // Update Guess record
        Optional<Guess> latestGuessOpt = guessRepository.findFirstBySessionIdOrderByCreatedAtDesc(sessionId);
        if (latestGuessOpt.isPresent()) {
            Guess latestGuess = latestGuessOpt.get();
            latestGuess.setIsCorrect(true);
            guessRepository.save(latestGuess);
        } else {
            Guess confirmedGuess = Guess.builder()
                    .session(session)
                    .candidate(guessedCandidate)
                    .confidence(session.getTopConfidence())
                    .questionNumber(session.getQuestionCount())
                    .isCorrect(true)
                    .build();
            guessRepository.save(confirmedGuess);
        }

        // Update candidate popularity & telemetry
        guessedCandidate.setTimesGuessed(guessedCandidate.getTimesGuessed() + 1);
        guessedCandidate.setTimesCorrect(guessedCandidate.getTimesCorrect() + 1);
        guessedCandidate.setPopularityScore(Math.min(500.0, guessedCandidate.getPopularityScore() + 1.0));
        candidateRepository.save(guessedCandidate);

        // Gently reinforce verified candidate attributes from unambiguous YES/NO answers
        List<GameAnswer> answers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);
        reinforceConfirmedCandidateAttributes(guessedCandidate, answers);

        session.setStatus(SessionStatus.WON);
        session.setTopCandidate(guessedCandidate);
        sessionRepository.save(session);

        if (request != null && (request.comment() != null || request.rating() != null)) {
            UserFeedback fb = UserFeedback.builder()
                    .session(session)
                    .actualCandidate(guessedCandidate)
                    .rating(request.rating())
                    .comment(request.comment())
                    .moderationStatus(ModerationStatus.APPROVED)
                    .build();
            feedbackRepository.save(fb);
        }

        SessionInternalState internalState = deserializeState(session.getStateJson());
        return evaluateSessionAndBuildResponse(session, answers, internalState, false);
    }

    @Transactional
    public GameStateResponse rejectGuess(String sessionId, RejectGuessRequest request) {
        GameSession session = loadValidSession(sessionId);
        Long rejectedId = (request != null && request.rejectedCandidateId() != null)
                ? request.rejectedCandidateId()
                : (session.getTopCandidate() != null ? session.getTopCandidate().getId() : null);

        if (rejectedId == null) {
            throw new BadRequestException("No active guess to reject.");
        }

        Optional<Guess> latestGuessOpt = guessRepository.findFirstBySessionIdOrderByCreatedAtDesc(sessionId);
        if (latestGuessOpt.isPresent()) {
            Guess latestGuess = latestGuessOpt.get();
            latestGuess.setIsCorrect(false);
            guessRepository.save(latestGuess);
        }

        candidateRepository.findById(rejectedId).ifPresent(cand -> {
            cand.setTimesGuessed(cand.getTimesGuessed() + 1);
            candidateRepository.save(cand);
        });

        SessionInternalState internalState = deserializeState(session.getStateJson());
        internalState.rejectedCandidateIds.add(rejectedId);
        internalState.lastRejectStep = session.getQuestionCount();

        session.setRejectCount(session.getRejectCount() + 1);
        session.setStateJson(serializeState(internalState));

        List<GameAnswer> answers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);

        if (session.getRejectCount() >= 3 || session.getQuestionCount() >= props.getMaxQuestionsPerSession()) {
            session.setStatus(SessionStatus.LOST);
        } else {
            session.setStatus(SessionStatus.IN_PROGRESS);
        }
        sessionRepository.save(session);

        return evaluateSessionAndBuildResponse(session, answers, internalState, false);
    }

    @Transactional
    public Map<String, Object> submitLearningFeedback(String sessionId, LearnFeedbackRequest request) {
        GameSession session = loadValidSession(sessionId);
        List<GameAnswer> answers = answerRepository.findBySessionIdOrderByStepNumberAsc(sessionId);

        Map<String, Double> sessionAttributes = new LinkedHashMap<>();
        for (GameAnswer ans : answers) {
            sessionAttributes.put(ans.getAttribute().getCode(), ans.getAnswerWeight());
        }
        if (request.customAttributes() != null) {
            sessionAttributes.putAll(request.customAttributes());
        }

        String attributesJson;
        try {
            attributesJson = objectMapper.writeValueAsString(sessionAttributes);
        } catch (Exception e) {
            attributesJson = "{}";
        }

        session.setStatus(SessionStatus.LOST);
        sessionRepository.save(session);

        if (request.existingCandidateId() != null) {
            Candidate existing = candidateRepository.findById(request.existingCandidateId())
                    .orElseThrow(() -> new ResourceNotFoundException("Candidate not found: " + request.existingCandidateId()));

            UserFeedback feedback = UserFeedback.builder()
                    .session(session)
                    .actualCandidate(existing)
                    .submittedName(existing.getName())
                    .comment(request.comment())
                    .attributeCorrectionsJson(attributesJson)
                    .moderationStatus(ModerationStatus.PENDING)
                    .build();
            feedbackRepository.save(feedback);

            return Map.of(
                    "status", "QUEUED_FOR_MODERATION",
                    "type", "EXISTING_CANDIDATE_FEEDBACK",
                    "candidateName", existing.getName(),
                    "message", "Thank you! Your attribute feedback for " + existing.getName() + " has been queued for moderation to refine future predictions."
            );
        } else if (request.newCandidateName() != null && !request.newCandidateName().isBlank()) {
            String cleanName = request.newCandidateName().trim();
            validateImageUrl(request.imageUrl());

            Category cat = null;
            if (request.categoryId() != null) {
                cat = categoryRepository.findById(request.categoryId()).orElse(null);
            }
            if (cat == null) {
                cat = session.getCategory() != null
                        ? session.getCategory()
                        : categoryRepository.findByActiveTrueOrderByDisplayOrderAscNameAsc().stream().findFirst()
                        .orElseThrow(() -> new BadRequestException("No active categories found."));
            }

            CandidateSubmission submission = CandidateSubmission.builder()
                    .submittedBySession(session)
                    .name(cleanName)
                    .category(cat)
                    .description(request.description() != null && !request.description().isBlank()
                            ? request.description().trim()
                            : "Player-submitted entity from Oraculum game session.")
                    .imageUrl(request.imageUrl() != null && !request.imageUrl().isBlank()
                            ? request.imageUrl().trim()
                            : "https://api.dicebear.com/9.x/bottts-neutral/svg?seed=" + cleanName.replaceAll("\\s+", ""))
                    .proposedAttributesJson(attributesJson)
                    .status(ModerationStatus.PENDING)
                    .build();
            submission = submissionRepository.save(submission);

            return Map.of(
                    "status", "QUEUED_FOR_MODERATION",
                    "type", "NEW_CANDIDATE_SUBMISSION",
                    "submissionId", submission.getId(),
                    "candidateName", cleanName,
                    "message", "Your new candidate '" + cleanName + "' and its attribute profile have been submitted to the moderation queue."
            );
        } else {
            throw new BadRequestException("Please provide either an existingCandidateId or a newCandidateName.");
        }
    }

    private GameStateResponse evaluateSessionAndBuildResponse(
            GameSession session,
            List<GameAnswer> answers,
            SessionInternalState internalState,
            boolean allowTriggeringNewGuess) {

        List<Candidate> eligibleCandidates = (session.getCategory() != null)
                ? candidateRepository.findVerifiedByCategoryId(session.getCategory().getId())
                : candidateRepository.findAllVerifiedWithCategory();

        // Fallback to all verified candidates if a custom category is currently empty
        if (eligibleCandidates.isEmpty()) {
            eligibleCandidates = candidateRepository.findAllVerifiedWithCategory();
        }

        List<Long> candidateIds = eligibleCandidates.stream().map(Candidate::getId).toList();
        List<CandidateAttribute> allAttrs = candidateIds.isEmpty()
                ? Collections.emptyList()
                : candidateAttributeRepository.findByCandidateIdsWithAttribute(candidateIds);

        Map<Long, Map<Long, AttributeEntry>> attrMapByCandidate = new HashMap<>();
        for (CandidateAttribute ca : allAttrs) {
            attrMapByCandidate
                    .computeIfAbsent(ca.getCandidate().getId(), k -> new HashMap<>())
                    .put(ca.getAttribute().getId(), new AttributeEntry(ca.getAttributeValue(), ca.getConfidence()));
        }

        List<CandidateProfile> profiles = eligibleCandidates.stream()
                .map(c -> new CandidateProfile(
                        c.getId(),
                        c.getName(),
                        c.getSlug(),
                        c.getCategory().getName(),
                        c.getDescription(),
                        c.getImageUrl(),
                        c.getPopularityScore(),
                        c.getTimesGuessed(),
                        attrMapByCandidate.getOrDefault(c.getId(), Collections.emptyMap())
                ))
                .toList();

        List<Question> activeQuestions = questionRepository.findAllActiveWithAttribute();
        Map<Long, Double> attributeWeights = activeQuestions.stream()
                .collect(Collectors.toMap(
                        q -> q.getAttribute().getId(),
                        q -> q.getAttribute().getWeight(),
                        (a, b) -> a
                ));

        List<AnsweredAttribute> answeredAttributes = answers.stream()
                .map(a -> new AnsweredAttribute(a.getAttribute().getId(), a.getAnswerType()))
                .toList();

        Set<Long> answeredAttributeIds = answers.stream()
                .map(a -> a.getAttribute().getId())
                .collect(Collectors.toSet());

        Map<String, AnswerType> answeredByCode = new HashMap<>();
        if (session.getCategory() != null) {
            String catSlug = session.getCategory().getSlug();
            switch (catSlug) {
                case "superheroes" -> {
                    answeredByCode.put("is_fictional", AnswerType.YES);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("is_superhero", AnswerType.YES);
                }
                case "anime" -> {
                    answeredByCode.put("is_fictional", AnswerType.YES);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("from_anime", AnswerType.YES);
                }
                case "celebrities" -> {
                    answeredByCode.put("is_fictional", AnswerType.NO);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("is_human", AnswerType.YES);
                }
                case "historical-figures" -> {
                    answeredByCode.put("is_fictional", AnswerType.NO);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("is_human", AnswerType.YES);
                    answeredByCode.put("is_historical_figure", AnswerType.YES);
                    answeredByCode.put("is_alive_today", AnswerType.NO);
                }
                case "animals" -> {
                    answeredByCode.put("is_fictional", AnswerType.NO);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("is_human", AnswerType.NO);
                    answeredByCode.put("is_animal_creature", AnswerType.YES);
                }
                case "vehicles" -> {
                    answeredByCode.put("is_living_being", AnswerType.NO);
                    answeredByCode.put("is_human", AnswerType.NO);
                    answeredByCode.put("is_vehicle_transport", AnswerType.YES);
                }
                case "objects" -> {
                    answeredByCode.put("is_living_being", AnswerType.NO);
                    answeredByCode.put("is_human", AnswerType.NO);
                    answeredByCode.put("is_everyday_object", AnswerType.YES);
                }
                case "sports" -> {
                    answeredByCode.put("is_fictional", AnswerType.NO);
                    answeredByCode.put("is_living_being", AnswerType.YES);
                    answeredByCode.put("is_human", AnswerType.YES);
                    answeredByCode.put("is_athlete_sports", AnswerType.YES);
                }
                case "geography-history" -> {
                    answeredByCode.put("is_fictional", AnswerType.NO);
                    answeredByCode.put("is_living_being", AnswerType.NO);
                    answeredByCode.put("is_human", AnswerType.NO);
                    answeredByCode.put("is_place_or_monument", AnswerType.YES);
                }
            }
        }
        Map<String, Long> attrIdByCode = activeQuestions.stream()
                .collect(Collectors.toMap(
                        q -> q.getAttribute().getCode(),
                        q -> q.getAttribute().getId(),
                        (a, b) -> a
                ));

        for (GameAnswer ga : answers) {
            answeredByCode.put(ga.getAttribute().getCode(), ga.getAnswerType());
        }

        // Propagate logical implications so contradicting candidates are immediately down-weighted
        if (answeredByCode.get("is_male") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_female", AnswerType.NO);
        } else if (answeredByCode.get("is_female") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_male", AnswerType.NO);
        }

        // Any affirmative person-level answer implies human=YES and living_being=YES
        if (answeredByCode.get("is_alive_today") == AnswerType.YES
                || answeredByCode.get("is_historical_figure") == AnswerType.YES
                || answeredByCode.get("is_athlete_sports") == AnswerType.YES
                || answeredByCode.get("is_cricket_related") == AnswerType.YES
                || answeredByCode.get("plays_football_soccer") == AnswerType.YES
                || answeredByCode.get("plays_basketball_other_sport") == AnswerType.YES
                || answeredByCode.get("is_actor_entertainer") == AnswerType.YES
                || answeredByCode.get("is_artist_musician") == AnswerType.YES
                || answeredByCode.get("is_scientist_inventor") == AnswerType.YES
                || answeredByCode.get("is_leader_ruler") == AnswerType.YES
                || answeredByCode.get("is_tech_billionaire") == AnswerType.YES
                || answeredByCode.get("is_youtuber_content_creator") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_human", AnswerType.YES);
            answeredByCode.putIfAbsent("is_living_being", AnswerType.YES);
        }

        if (answeredByCode.get("is_cricket_related") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_athlete_sports", AnswerType.YES);
            answeredByCode.putIfAbsent("plays_football_soccer", AnswerType.NO);
            answeredByCode.putIfAbsent("plays_basketball_other_sport", AnswerType.NO);
        }
        if (answeredByCode.get("plays_football_soccer") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_athlete_sports", AnswerType.YES);
            answeredByCode.putIfAbsent("is_cricket_related", AnswerType.NO);
            answeredByCode.putIfAbsent("plays_basketball_other_sport", AnswerType.NO);
        }
        if (answeredByCode.get("is_human") == AnswerType.YES) {
            answeredByCode.putIfAbsent("is_living_being", AnswerType.YES);
            answeredByCode.putIfAbsent("is_animal_creature", AnswerType.NO);
            answeredByCode.putIfAbsent("is_vehicle_transport", AnswerType.NO);
            answeredByCode.putIfAbsent("is_everyday_object", AnswerType.NO);
            answeredByCode.putIfAbsent("is_place_or_monument", AnswerType.NO);
            answeredByCode.putIfAbsent("is_food_or_cuisine", AnswerType.NO);
            answeredByCode.putIfAbsent("is_book_or_literature", AnswerType.NO);
        }
        if (answeredByCode.get("is_living_being") == AnswerType.NO) {
            answeredByCode.putIfAbsent("is_human", AnswerType.NO);
            answeredByCode.putIfAbsent("is_animal_creature", AnswerType.NO);
        }
        if (answeredByCode.get("is_fictional") == AnswerType.NO) {
            answeredByCode.putIfAbsent("is_superhero", AnswerType.NO);
            answeredByCode.putIfAbsent("from_marvel", AnswerType.NO);
            answeredByCode.putIfAbsent("from_dc", AnswerType.NO);
            answeredByCode.putIfAbsent("from_anime", AnswerType.NO);
        }
        if (answeredByCode.get("is_alive_today") == AnswerType.YES) {
            answeredByCode.putIfAbsent("lived_before_1900", AnswerType.NO);
        }

        List<AnsweredAttribute> effectiveAnsweredAttributes = new ArrayList<>(answeredAttributes);
        for (Map.Entry<String, AnswerType> implied : answeredByCode.entrySet()) {
            Long aId = attrIdByCode.get(implied.getKey());
            if (aId != null && !answeredAttributeIds.contains(aId)) {
                effectiveAnsweredAttributes.add(new AnsweredAttribute(aId, implied.getValue()));
                answeredAttributeIds.add(aId);
            }
        }

        Map<Long, Double> posteriors = predictionEngine.computePosteriors(
                profiles,
                effectiveAnsweredAttributes,
                internalState.rejectedCandidateIds,
                attributeWeights
        );

        List<QuestionCandidate> questionCandidates = activeQuestions.stream()
                .map(q -> new QuestionCandidate(
                        q.getId(),
                        q.getAttribute().getId(),
                        q.getAttribute().getCode(),
                        q.getAttribute().getName(),
                        q.getQuestionText(),
                        q.getAttribute().getWeight(),
                        q.getPriorityWeight()
                ))
                .toList();

        Optional<ScoredQuestion> nextScoredQuestionOpt = predictionEngine.selectNextQuestionWithContext(
                profiles,
                posteriors,
                questionCandidates,
                answeredAttributeIds,
                answeredByCode
        );

        int remainingUnanswered = nextScoredQuestionOpt.isEmpty()
                ? 0
                : (int) questionCandidates.stream()
                        .filter(q -> !answeredAttributeIds.contains(q.attributeId()))
                        .filter(q -> predictionEngine.isQuestionLogicallyRelevant(q.attributeCode(), answeredByCode))
                        .count();

        int questionsSinceLastReject = internalState.lastRejectStep > 0
                ? (session.getQuestionCount() - internalState.lastRejectStep)
                : 0;

        GuessDecision decision = predictionEngine.evaluateGuessDecision(
                profiles,
                posteriors,
                session.getQuestionCount(),
                remainingUnanswered,
                questionsSinceLastReject
        );

        Map<Long, Candidate> entityMap = eligibleCandidates.stream()
                .collect(Collectors.toMap(Candidate::getId, c -> c));

        if (decision.topCandidate() != null) {
            Candidate topEntity = entityMap.get(decision.topCandidate().candidate().candidateId());
            session.setTopCandidate(topEntity);
            session.setTopConfidence(decision.topCandidate().probability());
        }

        boolean readyToGuess = false;
        boolean fallbackRequired = decision.fallbackRequired() || session.getStatus() == SessionStatus.LOST;

        if (session.getStatus() == SessionStatus.GUESSED_WAITING) {
            readyToGuess = true;
        } else if (allowTriggeringNewGuess && decision.shouldGuess() && decision.topCandidate() != null) {
            readyToGuess = true;
            session.setStatus(SessionStatus.GUESSED_WAITING);
            Candidate topEntity = entityMap.get(decision.topCandidate().candidate().candidateId());
            if (topEntity != null) {
                Guess newGuess = Guess.builder()
                        .session(session)
                        .candidate(topEntity)
                        .confidence(decision.topCandidate().probability())
                        .questionNumber(session.getQuestionCount())
                        .isCorrect(null)
                        .build();
                guessRepository.save(newGuess);
            }
        } else if (allowTriggeringNewGuess && decision.fallbackRequired()) {
            fallbackRequired = true;
            session.setStatus(SessionStatus.LOST);
        }

        sessionRepository.save(session);

        QuestionDto nextQuestionDto = null;
        if (!readyToGuess && !fallbackRequired && session.getStatus() == SessionStatus.IN_PROGRESS && nextScoredQuestionOpt.isPresent()) {
            ScoredQuestion sq = nextScoredQuestionOpt.get();
            nextQuestionDto = new QuestionDto(
                    sq.question().questionId(),
                    sq.question().attributeId(),
                    sq.question().attributeCode(),
                    sq.question().attributeName(),
                    sq.question().questionText(),
                    Math.round(sq.informationGain() * 10000.0) / 10000.0,
                    Math.round(sq.currentEntropy() * 10000.0) / 10000.0,
                    session.getQuestionCount() + 1,
                    props.getMaxQuestionsPerSession()
            );
        }

        CandidatePredictionDto topPredDto = decision.topCandidate() != null
                ? toPredictionDto(decision.topCandidate(), entityMap)
                : null;

        List<CandidatePredictionDto> topContenderDtos = decision.topContenders().stream()
                .map(rc -> toPredictionDto(rc, entityMap))
                .toList();

        List<AnswerHistoryDto> historyDtos = answers.stream()
                .map(a -> new AnswerHistoryDto(
                        a.getStepNumber(),
                        a.getQuestion().getId(),
                        a.getAttribute().getCode(),
                        a.getQuestion().getQuestionText(),
                        a.getAnswerType(),
                        a.getAnswerWeight()
                ))
                .toList();

        int activeCount = (int) posteriors.values().stream().filter(p -> p >= 0.005).count();
        if (activeCount == 0 && !posteriors.isEmpty()) {
            activeCount = posteriors.size();
        }

        return new GameStateResponse(
                session.getId(),
                session.getStatus(),
                session.getCategory() != null ? session.getCategory().getSlug() : "all",
                session.getCategory() != null ? session.getCategory().getName() : "Everything",
                session.getQuestionCount(),
                props.getMaxQuestionsPerSession(),
                activeCount,
                Math.round(decision.entropy() * 10000.0) / 10000.0,
                readyToGuess,
                fallbackRequired,
                decision.guessTier(),
                nextQuestionDto,
                topPredDto,
                topContenderDtos,
                historyDtos,
                session.getExpiresAt()
        );
    }

    private void reinforceConfirmedCandidateAttributes(Candidate candidate, List<GameAnswer> answers) {
        if (!candidate.isVerified() || answers == null || answers.isEmpty()) {
            return;
        }
        for (GameAnswer ans : answers) {
            if (ans.getAnswerType() == AnswerType.DONT_KNOW) {
                continue;
            }
            Optional<CandidateAttribute> caOpt = candidateAttributeRepository
                    .findByCandidateIdAndAttributeId(candidate.getId(), ans.getAttribute().getId());
            if (caOpt.isPresent()) {
                CandidateAttribute ca = caOpt.get();
                int n = Math.min(100, ca.getSampleCount() + 1);
                double alpha = 0.05; // Gentle bounded update to prevent single-user poisoning
                double updatedVal = (1.0 - alpha) * ca.getAttributeValue() + alpha * ans.getAnswerWeight();
                ca.setAttributeValue(Math.clamp(updatedVal, 0.0, 1.0));
                ca.setSampleCount(n);
                ca.setConfidence(Math.min(0.99, ca.getConfidence() + 0.005));
                candidateAttributeRepository.save(ca);
            }
        }
    }

    private CandidatePredictionDto toPredictionDto(RankedCandidate rc, Map<Long, Candidate> entityMap) {
        Candidate entity = entityMap.get(rc.candidate().candidateId());
        String catSlug = (entity != null && entity.getCategory() != null) ? entity.getCategory().getSlug() : "all";
        return new CandidatePredictionDto(
                rc.candidate().candidateId(),
                rc.candidate().name(),
                rc.candidate().slug(),
                rc.candidate().categoryName(),
                catSlug,
                rc.candidate().description(),
                rc.candidate().imageUrl(),
                Math.round(rc.probability() * 10000.0) / 10000.0,
                rc.candidate().popularityScore()
        );
    }

    private GameSession loadValidSession(String sessionId) {
        GameSession session = sessionRepository.findById(sessionId)
                .orElseThrow(() -> new ResourceNotFoundException("Game session not found: " + sessionId));
        if (session.getExpiresAt() != null && session.getExpiresAt().isBefore(Instant.now())) {
            session.setStatus(SessionStatus.ABANDONED);
            sessionRepository.save(session);
            throw new BadRequestException("Game session has expired. Please start a new game.");
        }
        return session;
    }

    private void validateImageUrl(String imageUrl) {
        if (imageUrl == null || imageUrl.isBlank()) return;
        String trimmed = imageUrl.trim().toLowerCase();
        if (!(trimmed.startsWith("https://") || trimmed.startsWith("http://") || trimmed.startsWith("/"))) {
            throw new BadRequestException("Image URL must be a valid HTTP/HTTPS URL.");
        }
    }

    private String serializeState(SessionInternalState state) {
        try {
            return objectMapper.writeValueAsString(state);
        } catch (Exception e) {
            return "{}";
        }
    }

    private SessionInternalState deserializeState(String json) {
        if (json == null || json.isBlank()) {
            return new SessionInternalState();
        }
        try {
            return objectMapper.readValue(json, new TypeReference<SessionInternalState>() {});
        } catch (Exception e) {
            return new SessionInternalState();
        }
    }
}
