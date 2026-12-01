package com.oraculum.engine;

import com.oraculum.config.PredictionProperties;
import com.oraculum.engine.BayesianPredictionEngine.*;
import com.oraculum.model.AnswerType;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.util.*;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.within;

class BayesianPredictionEngineTest {

    private BayesianPredictionEngine engine;
    private PredictionProperties props;
    private List<CandidateProfile> sampleCandidates;
    private List<QuestionCandidate> sampleQuestions;

    @BeforeEach
    void setUp() {
        props = new PredictionProperties();
        props.setStrongGuessThreshold(0.90);
        props.setConsiderGuessThreshold(0.70);
        props.setMinQuestionsBeforeGuess(3);
        props.setConsiderGuessMinQuestions(4);
        props.setMaxQuestionsPerSession(20);
        props.setLaplaceSmoothing(0.08);
        props.setPriorAlpha(10.0);

        engine = new BayesianPredictionEngine(props);

        // Create 4 distinct candidates for unit tests
        sampleCandidates = List.of(
                new CandidateProfile(1L, "Spider-Man", "spider-man", "Superheroes", "Wall-crawler", null, 95.0, 10, Map.of(
                        101L, new AttributeEntry(1.0, 0.95), // is_fictional = YES
                        102L, new AttributeEntry(1.0, 0.95), // from_marvel = YES
                        103L, new AttributeEntry(1.0, 0.95), // has_superpowers = YES
                        104L, new AttributeEntry(0.0, 0.95)  // is_vehicle = NO
                )),
                new CandidateProfile(2L, "Batman", "batman", "Superheroes", "Dark Knight", null, 95.0, 10, Map.of(
                        101L, new AttributeEntry(1.0, 0.95), // is_fictional = YES
                        102L, new AttributeEntry(0.0, 0.95), // from_marvel = NO
                        103L, new AttributeEntry(0.0, 0.95), // has_superpowers = NO
                        104L, new AttributeEntry(0.0, 0.95)  // is_vehicle = NO
                )),
                new CandidateProfile(3L, "Albert Einstein", "albert-einstein", "Historical", "Physicist", null, 90.0, 8, Map.of(
                        101L, new AttributeEntry(0.0, 0.95), // is_fictional = NO
                        102L, new AttributeEntry(0.0, 0.95), // from_marvel = NO
                        103L, new AttributeEntry(0.0, 0.95), // has_superpowers = NO
                        104L, new AttributeEntry(0.0, 0.95)  // is_vehicle = NO
                )),
                new CandidateProfile(4L, "Ferrari Sports Car", "ferrari", "Vehicles", "Supercar", null, 85.0, 5, Map.of(
                        101L, new AttributeEntry(0.0, 0.95), // is_fictional = NO
                        102L, new AttributeEntry(0.0, 0.95), // from_marvel = NO
                        103L, new AttributeEntry(0.0, 0.95), // has_superpowers = NO
                        104L, new AttributeEntry(1.0, 0.95)  // is_vehicle = YES
                ))
        );

        sampleQuestions = List.of(
                new QuestionCandidate(1L, 101L, "is_fictional", "Fictional", "Is it fictional?", 2.0, 2.0),
                new QuestionCandidate(2L, 102L, "from_marvel", "Marvel", "Is it from Marvel?", 2.0, 2.0),
                new QuestionCandidate(3L, 103L, "has_superpowers", "Powers", "Does it have superpowers?", 1.8, 1.8),
                new QuestionCandidate(4L, 104L, "is_vehicle", "Vehicle", "Is it a vehicle?", 2.0, 2.0)
        );
    }

    @Test
    @DisplayName("1. Priors normalize to 1.0 and respect excluded candidate IDs")
    void testComputePriorsAndExclusions() {
        Map<Long, Double> priors = engine.computePriors(sampleCandidates, Collections.emptySet());
        assertThat(priors).hasSize(4);
        double sum = priors.values().stream().mapToDouble(Double::doubleValue).sum();
        assertThat(sum).isCloseTo(1.0, within(1e-9));

        Map<Long, Double> priorsExcluded = engine.computePriors(sampleCandidates, Set.of(1L, 2L));
        assertThat(priorsExcluded).hasSize(2).doesNotContainKeys(1L, 2L);
        double sumExcluded = priorsExcluded.values().stream().mapToDouble(Double::doubleValue).sum();
        assertThat(sumExcluded).isCloseTo(1.0, within(1e-9));
    }

    @Test
    @DisplayName("2. Bayesian updating shifts posterior probability toward matching candidate and maintains smoothing")
    void testBayesianPosteriorUpdating() {
        Map<Long, Double> weights = Map.of(101L, 2.0, 102L, 2.0, 103L, 1.8, 104L, 2.0);
        List<AnsweredAttribute> answers = List.of(
                new AnsweredAttribute(101L, AnswerType.YES),      // Fictional = YES (Spider-Man, Batman)
                new AnsweredAttribute(102L, AnswerType.YES),      // Marvel = YES (Spider-Man)
                new AnsweredAttribute(103L, AnswerType.PROBABLY)  // Superpowers = PROBABLY (Spider-Man)
        );

        Map<Long, Double> posteriors = engine.computePosteriors(sampleCandidates, answers, Collections.emptySet(), weights);
        double sum = posteriors.values().stream().mapToDouble(Double::doubleValue).sum();
        assertThat(sum).isCloseTo(1.0, within(1e-9));

        // Spider-Man (1L) must have highest posterior (> 0.90)
        assertThat(posteriors.get(1L)).isGreaterThan(0.90);
        // Laplace smoothing ensures non-matching candidates never hit exactly 0.0
        assertThat(posteriors.get(2L)).isGreaterThan(0.0);
        assertThat(posteriors.get(3L)).isGreaterThan(0.0);
    }

    @Test
    @DisplayName("3. Information Gain selects question that splits candidates most effectively and never repeats answered attributes")
    void testInformationGainAndNoRepeat() {
        Map<Long, Double> priors = engine.computePriors(sampleCandidates, Collections.emptySet());

        // Attribute 101 (is_fictional) splits the 4 candidates 2 vs 2 (50/50 split!), whereas 102/103/104 split 1 vs 3
        double ig101 = engine.calculateInformationGain(101L, 2.0, sampleCandidates, priors);
        double ig102 = engine.calculateInformationGain(102L, 2.0, sampleCandidates, priors);

        assertThat(ig101).isGreaterThan(ig102);

        Optional<ScoredQuestion> firstQuestion = engine.selectNextQuestion(
                sampleCandidates, priors, sampleQuestions, Collections.emptySet()
        );
        assertThat(firstQuestion).isPresent();
        assertThat(firstQuestion.get().question().attributeId()).isEqualTo(101L);

        // Once 101L is answered, selectNextQuestion must never return 101L again
        Optional<ScoredQuestion> secondQuestion = engine.selectNextQuestion(
                sampleCandidates, priors, sampleQuestions, Set.of(101L)
        );
        assertThat(secondQuestion).isPresent();
        assertThat(secondQuestion.get().question().attributeId()).isNotEqualTo(101L);
    }

    @Test
    @DisplayName("4. Handles DONT_KNOW answers and missing attributes gracefully without crashing or zeroing candidates")
    void testUnknownAnswersAndMissingAttributes() {
        CandidateProfile sparseCandidate = new CandidateProfile(
                99L, "Mystery Entity", "mystery", "Objects", "Sparse", null, 50.0, 0, Collections.emptyMap()
        );
        List<CandidateProfile> pool = List.of(sampleCandidates.get(0), sparseCandidate);
        List<AnsweredAttribute> answers = List.of(
                new AnsweredAttribute(101L, AnswerType.DONT_KNOW),
                new AnsweredAttribute(102L, AnswerType.YES)
        );

        Map<Long, Double> posteriors = engine.computePosteriors(pool, answers, Collections.emptySet(), Map.of(101L, 2.0, 102L, 2.0));
        assertThat(posteriors.get(1L)).isGreaterThan(0.0);
        assertThat(posteriors.get(99L)).isGreaterThan(0.0);
        assertThat(posteriors.get(1L) + posteriors.get(99L)).isCloseTo(1.0, within(1e-9));
    }

    @Test
    @DisplayName("5. Evaluates guess thresholds (90%+ strong, 70-89% consider, <70% continue, empty candidate set)")
    void testGuessThresholdsAndEmptySet() {
        // Empty set test
        GuessDecision emptyDecision = engine.evaluateGuessDecision(Collections.emptyList(), Collections.emptyMap(), 5, 10, 0);
        assertThat(emptyDecision.shouldGuess()).isFalse();
        assertThat(emptyDecision.fallbackRequired()).isTrue();
        assertThat(emptyDecision.guessTier()).isEqualTo("EMPTY_POOL");

        // Below 70%: continue asking
        Map<Long, Double> lowConfMap = Map.of(1L, 0.55, 2L, 0.45);
        GuessDecision continueDecision = engine.evaluateGuessDecision(sampleCandidates, lowConfMap, 4, 10, 0);
        assertThat(continueDecision.shouldGuess()).isFalse();
        assertThat(continueDecision.guessTier()).isEqualTo("CONTINUE");

        // 70-89% Consider threshold after enough questions and dominance
        Map<Long, Double> considerMap = Map.of(1L, 0.78, 2L, 0.22);
        GuessDecision considerDecision = engine.evaluateGuessDecision(sampleCandidates, considerMap, 5, 10, 0);
        assertThat(considerDecision.shouldGuess()).isTrue();
        assertThat(considerDecision.guessTier()).isEqualTo("CONSIDER");

        // 90%+ Strong threshold
        Map<Long, Double> strongMap = Map.of(1L, 0.94, 2L, 0.06);
        GuessDecision strongDecision = engine.evaluateGuessDecision(sampleCandidates, strongMap, 4, 10, 0);
        assertThat(strongDecision.shouldGuess()).isTrue();
        assertThat(strongDecision.guessTier()).isEqualTo("STRONG");
    }
}
