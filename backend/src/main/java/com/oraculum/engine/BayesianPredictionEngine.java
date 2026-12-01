package com.oraculum.engine;

import com.oraculum.config.PredictionProperties;
import com.oraculum.model.AnswerType;
import org.springframework.stereotype.Component;

import java.util.*;
import java.util.stream.Collectors;

@Component
public class BayesianPredictionEngine {

    private final PredictionProperties props;

    public BayesianPredictionEngine(PredictionProperties props) {
        this.props = props;
    }

    public record AttributeEntry(double value, double confidence) {}

    public record CandidateProfile(
            Long candidateId,
            String name,
            String slug,
            String categoryName,
            String description,
            String imageUrl,
            double popularityScore,
            long timesGuessed,
            Map<Long, AttributeEntry> attributes
    ) {}

    public record QuestionCandidate(
            Long questionId,
            Long attributeId,
            String attributeCode,
            String attributeName,
            String questionText,
            double attributeWeight,
            double priorityWeight
    ) {}

    public record AnsweredAttribute(
            Long attributeId,
            AnswerType answerType
    ) {}

    public record ScoredQuestion(
            QuestionCandidate question,
            double informationGain,
            double currentEntropy,
            double expectedEntropy,
            double effectiveScore
    ) {}

    public record RankedCandidate(
            CandidateProfile candidate,
            double probability
    ) {}

    public record GuessDecision(
            boolean shouldGuess,
            boolean fallbackRequired,
            String guessTier,
            RankedCandidate topCandidate,
            List<RankedCandidate> topContenders,
            double entropy
    ) {}

    /**
     * Computes normalized prior probabilities P(c) across eligible candidates using popularity score and Laplace smoothing.
     */
    public Map<Long, Double> computePriors(List<CandidateProfile> candidates, Set<Long> excludedCandidateIds) {
        if (candidates == null || candidates.isEmpty()) {
            return Collections.emptyMap();
        }
        Set<Long> excluded = excludedCandidateIds != null ? excludedCandidateIds : Collections.emptySet();
        List<CandidateProfile> active = candidates.stream()
                .filter(c -> !excluded.contains(c.candidateId()))
                .toList();

        if (active.isEmpty()) {
            return Collections.emptyMap();
        }

        double alpha = Math.max(1.0, props.getPriorAlpha());
        Map<Long, Double> rawScores = new LinkedHashMap<>();
        double sum = 0.0;
        for (CandidateProfile c : active) {
            double popularity = Math.max(1.0, c.popularityScore());
            double guessedBonus = 0.5 * Math.min(200, Math.max(0, c.timesGuessed()));
            double weight = popularity + guessedBonus + alpha;
            rawScores.put(c.candidateId(), weight);
            sum += weight;
        }

        Map<Long, Double> priors = new LinkedHashMap<>();
        for (Map.Entry<Long, Double> entry : rawScores.entrySet()) {
            priors.put(entry.getKey(), entry.getValue() / sum);
        }
        return priors;
    }

    /**
     * Computes smoothed likelihood P(answer | candidate, attribute).
     */
    public double calculateLikelihood(AnswerType answerType, AttributeEntry attrEntry, double attributeWeight) {
        double u = answerType.getWeight();
        double epsilon = Math.clamp(props.getLaplaceSmoothing(), 0.01, 0.20);

        double v = attrEntry != null ? Math.clamp(attrEntry.value(), 0.0, 1.0) : 0.5;
        double w = attrEntry != null ? Math.clamp(attrEntry.confidence(), 0.0, 1.0) : 0.0;

        if (answerType == AnswerType.DONT_KNOW) {
            return 1.0 - (0.08 * w * Math.abs(2.0 * v - 1.0));
        }

        double matchCloseness = 1.0 - Math.abs(u - v);
        double smoothedMatch = epsilon + (1.0 - 2.0 * epsilon) * matchCloseness;
        double blended = (1.0 - w) * 0.42 + w * smoothedMatch;

        double gamma = Math.clamp(attributeWeight, 0.6, 2.5);
        double likelihood = Math.pow(blended, gamma);
        return Math.max(epsilon * 0.20, likelihood);
    }

    /**
     * Performs sequential Bayesian updating across all answers in the session.
     */
    public Map<Long, Double> computePosteriors(
            List<CandidateProfile> candidates,
            List<AnsweredAttribute> answers,
            Set<Long> excludedCandidateIds,
            Map<Long, Double> attributeWeights) {

        Map<Long, Double> posteriors = new LinkedHashMap<>(computePriors(candidates, excludedCandidateIds));
        if (posteriors.isEmpty() || answers == null || answers.isEmpty()) {
            return posteriors;
        }

        Map<Long, CandidateProfile> candidateMap = candidates.stream()
                .collect(Collectors.toMap(CandidateProfile::candidateId, c -> c));

        for (AnsweredAttribute ans : answers) {
            if (ans == null || ans.attributeId() == null || ans.answerType() == null) {
                continue;
            }
            Long attrId = ans.attributeId();
            double attrWeight = attributeWeights != null
                    ? attributeWeights.getOrDefault(attrId, 1.0)
                    : 1.0;

            double stepSum = 0.0;
            for (Map.Entry<Long, Double> entry : posteriors.entrySet()) {
                Long cid = entry.getKey();
                double prior = entry.getValue();
                CandidateProfile profile = candidateMap.get(cid);
                AttributeEntry attrEntry = (profile != null && profile.attributes() != null)
                        ? profile.attributes().get(attrId)
                        : null;

                double likelihood = calculateLikelihood(ans.answerType(), attrEntry, attrWeight);
                double unnormalized = prior * likelihood;
                entry.setValue(unnormalized);
                stepSum += unnormalized;
            }

            if (stepSum > 0.0) {
                for (Map.Entry<Long, Double> entry : posteriors.entrySet()) {
                    entry.setValue(entry.getValue() / stepSum);
                }
            } else {
                double uniform = 1.0 / posteriors.size();
                posteriors.replaceAll((k, v) -> uniform);
            }
        }

        return posteriors;
    }

    /**
     * Ranks candidates in descending order of posterior probability.
     */
    public List<RankedCandidate> rankCandidates(List<CandidateProfile> candidates, Map<Long, Double> posteriors) {
        if (candidates == null || posteriors == null || posteriors.isEmpty()) {
            return Collections.emptyList();
        }
        return candidates.stream()
                .filter(c -> posteriors.containsKey(c.candidateId()))
                .map(c -> new RankedCandidate(c, posteriors.getOrDefault(c.candidateId(), 0.0)))
                .sorted(Comparator.comparingDouble(RankedCandidate::probability).reversed()
                        .thenComparing(rc -> rc.candidate().popularityScore(), Comparator.reverseOrder()))
                .toList();
    }

    /**
     * Calculates Shannon Entropy H(C) = - sum P(c) * log2(P(c)).
     */
    public double calculateEntropy(Collection<Double> probabilities) {
        if (probabilities == null || probabilities.isEmpty()) {
            return 0.0;
        }
        double entropy = 0.0;
        for (Double p : probabilities) {
            if (p != null && p > 1e-12) {
                entropy -= p * (Math.log(p) / Math.log(2.0));
            }
        }
        return Math.max(0.0, entropy);
    }

    /**
     * Calculates the expected Information Gain IG(question) = H(C) - E[H(C | answer)].
     */
    public double calculateInformationGain(
            Long attributeId,
            double attributeWeight,
            List<CandidateProfile> activeCandidates,
            Map<Long, Double> currentPosteriors) {

        if (activeCandidates == null || activeCandidates.size() <= 1 || currentPosteriors.isEmpty()) {
            return 0.0;
        }

        double currentEntropy = calculateEntropy(currentPosteriors.values());
        if (currentEntropy <= 1e-9) {
            return 0.0;
        }

        AnswerType[] possibleAnswers = AnswerType.values();
        double expectedConditionalEntropy = 0.0;

        for (AnswerType ansType : possibleAnswers) {
            double pAnswer = 0.0;
            Map<Long, Double> unnormalizedGivenAnswer = new HashMap<>(activeCandidates.size());

            for (CandidateProfile cand : activeCandidates) {
                double pCand = currentPosteriors.getOrDefault(cand.candidateId(), 0.0);
                if (pCand <= 1e-12) continue;

                AttributeEntry attrEntry = cand.attributes() != null ? cand.attributes().get(attributeId) : null;
                double userResponseProb = estimateUserAnswerProbability(ansType, attrEntry);
                pAnswer += pCand * userResponseProb;

                double likelihood = calculateLikelihood(ansType, attrEntry, attributeWeight);
                unnormalizedGivenAnswer.put(cand.candidateId(), pCand * likelihood);
            }

            if (pAnswer > 1e-9 && !unnormalizedGivenAnswer.isEmpty()) {
                double normSum = unnormalizedGivenAnswer.values().stream().mapToDouble(Double::doubleValue).sum();
                if (normSum > 0.0) {
                    List<Double> conditionalPosteriors = unnormalizedGivenAnswer.values().stream()
                            .map(v -> v / normSum)
                            .toList();
                    double conditionalEntropy = calculateEntropy(conditionalPosteriors);
                    expectedConditionalEntropy += pAnswer * conditionalEntropy;
                }
            }
        }

        return Math.max(0.0, currentEntropy - expectedConditionalEntropy);
    }

    /**
     * Standard question selector delegating to context-aware selector.
     */
    public Optional<ScoredQuestion> selectNextQuestion(
            List<CandidateProfile> candidates,
            Map<Long, Double> currentPosteriors,
            List<QuestionCandidate> availableQuestions,
            Set<Long> answeredAttributeIds) {

        return selectNextQuestionWithContext(candidates, currentPosteriors, availableQuestions, answeredAttributeIds, Collections.emptyMap());
    }

    /**
     * Context-aware question selector that prunes logically redundant/contradictory questions
     * AND drops questions with zero Information Gain among the viable contenders.
     */
    public Optional<ScoredQuestion> selectNextQuestionWithContext(
            List<CandidateProfile> candidates,
            Map<Long, Double> currentPosteriors,
            List<QuestionCandidate> availableQuestions,
            Set<Long> answeredAttributeIds,
            Map<String, AnswerType> answeredByCode) {

        if (candidates == null || candidates.isEmpty() || availableQuestions == null || availableQuestions.isEmpty()) {
            return Optional.empty();
        }

        Set<Long> answered = answeredAttributeIds != null ? answeredAttributeIds : Collections.emptySet();
        Map<String, AnswerType> codeHistory = answeredByCode != null ? answeredByCode : Collections.emptyMap();

        List<RankedCandidate> ranked = rankCandidates(candidates, currentPosteriors);
        if (ranked.isEmpty()) {
            return Optional.empty();
        }

        List<CandidateProfile> viablePool = new ArrayList<>();
        Map<Long, Double> focusedPosteriors = new LinkedHashMap<>();
        double mass = 0.0;
        for (RankedCandidate rc : ranked) {
            if (viablePool.size() < 20 && (rc.probability() >= 0.005 || viablePool.size() < 6)) {
                viablePool.add(rc.candidate());
                focusedPosteriors.put(rc.candidate().candidateId(), rc.probability());
                mass += rc.probability();
            }
        }
        if (mass > 0.0) {
            final double norm = mass;
            focusedPosteriors.replaceAll((k, v) -> v / norm);
        }

        double currentEntropy = calculateEntropy(focusedPosteriors.values());

        List<QuestionCandidate> unansweredQuestions = availableQuestions.stream()
                .filter(q -> !answered.contains(q.attributeId()))
                .filter(q -> isQuestionLogicallyRelevant(q.attributeCode(), codeHistory))
                .toList();

        if (unansweredQuestions.isEmpty()) {
            return Optional.empty();
        }

        ScoredQuestion best = null;
        int stepCount = answered.size();

        for (QuestionCandidate q : unansweredQuestions) {
            double ig = calculateInformationGain(
                    q.attributeId(),
                    q.attributeWeight(),
                    viablePool,
                    focusedPosteriors
            );

            // Check if this question separates the top contenders
            double topTwoSeparationBonus = 1.0;
            if (ranked.size() >= 2 && ranked.get(0).probability() >= 0.12) {
                AttributeEntry a1 = ranked.get(0).candidate().attributes().get(q.attributeId());
                AttributeEntry a2 = ranked.get(1).candidate().attributes().get(q.attributeId());
                double v1 = (a1 != null && a1.confidence() >= 0.5) ? a1.value() : 0.5;
                double v2 = (a2 != null && a2.confidence() >= 0.5) ? a2.value() : 0.5;
                double diff = Math.abs(v1 - v2);
                if (diff >= 0.5) {
                    topTwoSeparationBonus = 1.60 + 0.50 * diff;
                }
            }

            double hierarchyFactor = computeHierarchyFactor(q.attributeCode(), stepCount);
            double coverage = computeAttributeCoverage(q.attributeId(), viablePool, focusedPosteriors);
            double priorityFactor = 0.85 + 0.15 * Math.clamp(q.priorityWeight(), 0.5, 2.5);

            double effectiveScore = ig
                    * (0.35 + 0.65 * coverage)
                    * priorityFactor
                    * topTwoSeparationBonus
                    * hierarchyFactor;

            ScoredQuestion scored = new ScoredQuestion(
                    q,
                    ig,
                    currentEntropy,
                    Math.max(0.0, currentEntropy - ig),
                    effectiveScore
            );

            if (best == null || scored.effectiveScore() > best.effectiveScore()) {
                best = scored;
            }
        }

        // CRITICAL: If after 4+ questions the best remaining question has near-zero Information Gain (< 0.008 bits),
        // return Optional.empty() so the engine immediately guesses the top candidate instead of asking 15 filler questions!
        if (best != null && stepCount >= 4 && best.informationGain() < 0.008) {
            return Optional.empty();
        }

        return Optional.ofNullable(best);
    }

    /**
     * Semantic ontology rules preventing contradictory, redundant, or out-of-domain questions.
     */
    public boolean isQuestionLogicallyRelevant(String attrCode, Map<String, AnswerType> history) {
        if (attrCode == null || history == null || history.isEmpty()) {
            return true;
        }

        boolean isFictionalYes = isAffirmative(history.get("is_fictional"));
        boolean isFictionalNo = isNegative(history.get("is_fictional"));
        boolean isLivingNo = isNegative(history.get("is_living_being"));
        boolean isMaleYes = isAffirmative(history.get("is_male"));
        boolean isFemaleYes = isAffirmative(history.get("is_female"));
        boolean isAnimalYes = isAffirmative(history.get("is_animal_creature"));
        boolean isVehicleYes = isAffirmative(history.get("is_vehicle_transport"));
        boolean isObjectYes = isAffirmative(history.get("is_everyday_object"));
        boolean isPlaceYes = isAffirmative(history.get("is_place_or_monument"));
        boolean isAliveYes = isAffirmative(history.get("is_alive_today"));
        boolean isAliveNo = isNegative(history.get("is_alive_today"));
        boolean isHistoricalYes = isAffirmative(history.get("is_historical_figure")) || isAffirmative(history.get("lived_before_1900"));
        boolean isCricketYes = isAffirmative(history.get("is_cricket_related"));
        boolean isFootballYes = isAffirmative(history.get("plays_football_soccer"));
        boolean isOtherSportYes = isAffirmative(history.get("plays_basketball_other_sport"));
        boolean isAthleteYes = isAffirmative(history.get("is_athlete_sports")) || isCricketYes || isFootballYes || isOtherSportYes;
        boolean isIndianYes = isAffirmative(history.get("is_indian_origin"));

        // Any affirmative person trait implies Human == YES and Living Being == YES!
        boolean isHumanYes = isAffirmative(history.get("is_human"))
                || isAliveYes || isHistoricalYes || isAthleteYes || isMaleYes || isFemaleYes
                || isAffirmative(history.get("is_actor_entertainer"))
                || isAffirmative(history.get("is_artist_musician"))
                || isAffirmative(history.get("is_scientist_inventor"))
                || isAffirmative(history.get("is_leader_ruler"))
                || isAffirmative(history.get("is_tech_billionaire"))
                || isAffirmative(history.get("is_youtuber_content_creator"));

        // 1. Gender mutual exclusion
        if ("is_female".equals(attrCode) && isMaleYes) return false;
        if ("is_male".equals(attrCode) && isFemaleYes) return false;

        // 2. If Human == YES, never ask if it is a human, living being, animal, vehicle, object, place, or food!
        if (isHumanYes) {
            if (Set.of(
                    "is_human", "is_living_being", "is_animal_creature", "is_mammal", "is_predator_carnivore",
                    "is_pet_domestic", "is_feline_cat_family", "is_canine_dog_family", "is_bird_feathered",
                    "is_reptile_dinosaur", "is_vehicle_transport", "has_wheels", "is_two_wheeled",
                    "is_everyday_object", "is_portable_handheld", "has_screen_display",
                    "is_place_or_monument", "is_country_or_city", "is_natural_landmark",
                    "is_food_or_cuisine", "is_book_or_literature", "is_alien_nonhuman_origin"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 3. If Cricket == YES, never ask if they are an athlete, or play football/basketball, or are a movie/music/science/mythology figure!
        if (isCricketYes) {
            if (Set.of(
                    "is_athlete_sports", "plays_football_soccer", "plays_basketball_other_sport",
                    "is_bollywood_hindi_star", "is_tamil_cinema_icon", "is_malayalam_cinema_icon",
                    "is_telugu_cinema_icon", "is_south_indian_cinema", "from_movie", "is_actor_entertainer",
                    "is_artist_musician", "is_scientist_inventor", "is_youtuber_content_creator",
                    "is_mythological_folklore", "uses_weapon_sword", "wears_cape", "wears_mask_helmet",
                    "is_detective_genius", "is_royal_noble", "entered_active_politics_party", "known_as_superstar_since_1970s"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 4. If Football == YES, never ask Cricket or Basketball or Cinema!
        if (isFootballYes) {
            if (Set.of(
                    "is_athlete_sports", "is_cricket_related", "plays_basketball_other_sport",
                    "is_associated_with_rcb_or_delhi", "is_wicketkeeper_or_goalkeeper",
                    "is_bollywood_hindi_star", "is_tamil_cinema_icon", "is_malayalam_cinema_icon",
                    "is_telugu_cinema_icon", "is_south_indian_cinema", "from_movie", "is_actor_entertainer",
                    "is_artist_musician", "is_scientist_inventor", "is_youtuber_content_creator",
                    "is_mythological_folklore", "uses_weapon_sword"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 5. If Athlete == NO, never ask sport-specific questions!
        if (isNegative(history.get("is_athlete_sports"))) {
            if (Set.of(
                    "is_cricket_related", "plays_football_soccer", "plays_basketball_other_sport",
                    "won_world_cup_championship", "wears_number_18_or_7_or_10", "wears_jersey_number_7",
                    "is_associated_with_rcb_or_delhi", "is_wicketkeeper_or_goalkeeper", "is_currently_retired"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 6. Geography mutual exclusions: If Indian == YES, exclude Korea, Japan, Europe, Americas!
        if (isIndianYes) {
            if (Set.of("is_korean_or_east_asian", "associated_with_japan", "from_europe_uk", "from_americas", "associated_with_ny").contains(attrCode)) {
                return false;
            }
        }
        if (isNegative(history.get("is_indian_origin"))) {
            if (Set.of("is_south_indian_cinema", "is_bollywood_hindi_star", "is_tamil_cinema_icon", "is_malayalam_cinema_icon", "is_telugu_cinema_icon", "is_associated_with_rcb_or_delhi").contains(attrCode)) {
                return false;
            }
        }
        if (isNegative(history.get("is_south_indian_cinema"))) {
            if (Set.of("is_tamil_cinema_icon", "is_malayalam_cinema_icon", "is_telugu_cinema_icon").contains(attrCode)) {
                return false;
            }
        }
        if (isAffirmative(history.get("is_tamil_cinema_icon")) && Set.of("is_malayalam_cinema_icon", "is_telugu_cinema_icon", "is_bollywood_hindi_star").contains(attrCode)) {
            return false;
        }
        if (isAffirmative(history.get("is_malayalam_cinema_icon")) && Set.of("is_tamil_cinema_icon", "is_telugu_cinema_icon", "is_bollywood_hindi_star").contains(attrCode)) {
            return false;
        }
        if (isAffirmative(history.get("is_telugu_cinema_icon")) && Set.of("is_tamil_cinema_icon", "is_malayalam_cinema_icon", "is_bollywood_hindi_star").contains(attrCode)) {
            return false;
        }
        if (isAffirmative(history.get("is_bollywood_hindi_star")) && Set.of("is_south_indian_cinema", "is_tamil_cinema_icon", "is_malayalam_cinema_icon", "is_telugu_cinema_icon").contains(attrCode)) {
            return false;
        }

        // 7. If Living Being == NO (Vehicle, Object, Monument, Food, Book), never ask Person/Character/Animal questions!
        if (isLivingNo || isVehicleYes || isObjectYes || isPlaceYes) {
            if (Set.of(
                    "is_human", "is_male", "is_female", "is_superhero", "is_villain",
                    "from_marvel", "from_dc", "has_superpowers", "wears_mask_helmet", "wears_cape",
                    "uses_weapon_sword", "is_child_teenager", "is_detective_genius", "is_royal_noble",
                    "has_spiky_distinct_hair", "is_alive_today", "is_historical_figure", "lived_before_1900",
                    "is_scientist_inventor", "is_leader_ruler", "is_artist_musician", "is_actor_entertainer",
                    "is_athlete_sports", "is_cricket_related", "plays_football_soccer", "plays_basketball_other_sport",
                    "won_world_cup_championship", "is_bollywood_hindi_star", "is_tamil_cinema_icon",
                    "is_malayalam_cinema_icon", "is_telugu_cinema_icon", "is_youtuber_content_creator",
                    "is_tech_billionaire", "is_animal_creature", "is_mammal", "is_predator_carnivore",
                    "is_pet_domestic", "is_feline_cat_family", "is_canine_dog_family", "is_bird_feathered",
                    "is_reptile_dinosaur", "can_climb_walls_webs", "uses_magic_sorcery", "is_mutant_xmen",
                    "is_pirate_ninja_shinobi", "hunts_demons_curses_titans", "is_associated_with_gotham",
                    "is_currently_retired", "is_wicketkeeper_or_goalkeeper", "wears_number_18_or_7_or_10",
                    "wears_jersey_number_7", "is_associated_with_rcb_or_delhi", "entered_active_politics_party",
                    "known_as_superstar_since_1970s", "has_facial_beard_mustache"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 8. If Animal == YES, never ask Human/Superhero/Celebrity/Vehicle/Place questions!
        if (isAnimalYes) {
            if (Set.of(
                    "is_human", "is_male", "is_female", "is_superhero", "is_villain", "from_marvel", "from_dc",
                    "wears_mask_helmet", "wears_cape", "uses_weapon_sword", "uses_high_tech_armor",
                    "is_alive_today", "is_historical_figure", "is_scientist_inventor", "is_leader_ruler",
                    "is_artist_musician", "is_actor_entertainer", "is_athlete_sports", "is_cricket_related",
                    "plays_football_soccer", "is_tech_billionaire", "is_vehicle_transport", "has_wheels",
                    "is_everyday_object", "is_place_or_monument", "is_food_or_cuisine", "is_book_or_literature",
                    "is_currently_retired", "is_wicketkeeper_or_goalkeeper", "wears_number_18_or_7_or_10",
                    "wears_jersey_number_7", "is_associated_with_rcb_or_delhi", "entered_active_politics_party",
                    "known_as_superstar_since_1970s", "has_facial_beard_mustache"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 9. If Fictional == NO (Real-world entity), never ask Fictional/Superhero/Anime questions!
        if (isFictionalNo) {
            if (Set.of(
                    "is_superhero", "is_villain", "from_marvel", "from_dc", "from_anime",
                    "from_video_game", "has_superpowers", "is_alien_nonhuman_origin",
                    "can_climb_walls_webs", "uses_magic_sorcery", "is_mutant_xmen",
                    "is_pirate_ninja_shinobi", "hunts_demons_curses_titans", "is_associated_with_gotham",
                    "is_mythological_folklore"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 10. If Fictional == YES, never ask Real-person biography/sports questions!
        if (isFictionalYes) {
            if (Set.of(
                    "is_alive_today", "is_historical_figure", "is_athlete_sports", "is_cricket_related",
                    "plays_football_soccer", "plays_basketball_other_sport", "won_world_cup_championship",
                    "is_youtuber_content_creator", "is_bollywood_hindi_star", "is_tamil_cinema_icon",
                    "is_malayalam_cinema_icon", "is_telugu_cinema_icon", "is_currently_retired",
                    "is_wicketkeeper_or_goalkeeper", "wears_number_18_or_7_or_10", "wears_jersey_number_7",
                    "is_associated_with_rcb_or_delhi", "entered_active_politics_party", "known_as_superstar_since_1970s"
            ).contains(attrCode)) {
                return false;
            }
        }

        // 11. Universe mutual exclusions (Marvel vs DC vs Anime)
        if (isAffirmative(history.get("from_marvel")) && Set.of("from_dc", "from_anime", "is_associated_with_gotham", "is_pirate_ninja_shinobi", "hunts_demons_curses_titans").contains(attrCode)) {
            return false;
        }
        if (isAffirmative(history.get("from_dc")) && Set.of("from_marvel", "from_anime", "is_mutant_xmen", "can_climb_walls_webs", "is_pirate_ninja_shinobi", "hunts_demons_curses_titans").contains(attrCode)) {
            return false;
        }
        if (isAffirmative(history.get("from_anime")) && Set.of("from_marvel", "from_dc", "is_associated_with_gotham", "is_mutant_xmen").contains(attrCode)) {
            return false;
        }

        // 12. Living vs Deceased historical mutual exclusions
        if (isAliveYes && Set.of("is_historical_figure", "lived_before_1900").contains(attrCode)) {
            return false;
        }
        if ((isHistoricalYes || isAliveNo) && "is_alive_today".equals(attrCode)) {
            return false;
        }

        return true;
    }

    private double computeHierarchyFactor(String attrCode, int stepCount) {
        if (attrCode == null) return 1.0;
        Set<String> tier1 = Set.of("is_fictional", "is_human", "is_living_being", "is_male", "is_female");
        Set<String> tier2 = Set.of(
                "is_superhero", "from_anime", "from_movie", "from_video_game", "is_alive_today",
                "is_actor_entertainer", "is_athlete_sports", "is_artist_musician", "is_scientist_inventor",
                "is_leader_ruler", "is_indian_origin", "is_animal_creature", "is_vehicle_transport",
                "is_everyday_object", "is_place_or_monument"
        );
        Set<String> hyperSpecific = Set.of(
                "can_climb_walls_webs", "is_associated_with_gotham", "is_mutant_xmen",
                "is_pirate_ninja_shinobi", "hunts_demons_curses_titans",
                "is_tamil_cinema_icon", "is_malayalam_cinema_icon", "is_telugu_cinema_icon", "is_bollywood_hindi_star",
                "is_currently_retired", "is_wicketkeeper_or_goalkeeper", "wears_number_18_or_7_or_10",
                "wears_jersey_number_7", "is_associated_with_rcb_or_delhi", "entered_active_politics_party",
                "known_as_superstar_since_1970s"
        );

        if (stepCount <= 2) {
            if (tier1.contains(attrCode)) return 1.45;
            if (hyperSpecific.contains(attrCode)) return 0.25;
        } else if (stepCount <= 4) {
            if (tier2.contains(attrCode)) return 1.25;
        }
        return 1.0;
    }

    private boolean isAffirmative(AnswerType t) {
        return t == AnswerType.YES || t == AnswerType.PROBABLY;
    }

    private boolean isNegative(AnswerType t) {
        return t == AnswerType.NO || t == AnswerType.PROBABLY_NOT;
    }

    /**
     * Evaluates whether the prediction engine should make a guess now, continue asking questions,
     * or trigger the low-confidence fallback discovery flow.
     */
    public GuessDecision evaluateGuessDecision(
            List<CandidateProfile> candidates,
            Map<Long, Double> posteriors,
            int questionsAsked,
            int remainingUnansweredQuestions,
            int questionsSinceLastReject) {

        List<RankedCandidate> ranked = rankCandidates(candidates, posteriors);
        double entropy = calculateEntropy(posteriors != null ? posteriors.values() : Collections.emptyList());

        if (ranked.isEmpty()) {
            return new GuessDecision(false, true, "EMPTY_POOL", null, Collections.emptyList(), 0.0);
        }

        RankedCandidate top = ranked.get(0);
        RankedCandidate second = ranked.size() > 1 ? ranked.get(1) : null;
        List<RankedCandidate> topContenders = ranked.stream().limit(5).toList();

        double topProb = top.probability();
        double secondProb = second != null ? second.probability() : 0.0;
        double dominanceRatio = secondProb > 1e-6 ? (topProb / secondProb) : 100.0;

        int activePoolSize = ranked.size();
        int minRequiredQuestions = activePoolSize <= 2 ? 2 : props.getMinQuestionsBeforeGuess();

        if (questionsSinceLastReject > 0 && questionsSinceLastReject < 2 && remainingUnansweredQuestions > 0 && activePoolSize > 1) {
            return new GuessDecision(false, false, "CONTINUE_POST_REJECT", top, topContenders, entropy);
        }

        if (questionsAsked < minRequiredQuestions && remainingUnansweredQuestions > 0) {
            if (!(questionsAsked >= 4 && topProb >= 0.90 && dominanceRatio >= 10.0)) {
                return new GuessDecision(false, false, "INSUFFICIENT_COVERAGE", top, topContenders, entropy);
            }
        }

        // 1. Strong Guess Threshold (88%+)
        if (topProb >= props.getStrongGuessThreshold()) {
            return new GuessDecision(true, false, "STRONG", top, topContenders, entropy);
        }

        // 2. Consider Guess Threshold (68% - 87%)
        if (topProb >= props.getConsiderGuessThreshold()) {
            boolean enoughQuestions = questionsAsked >= props.getConsiderGuessMinQuestions();
            boolean clearLead = dominanceRatio >= 2.0;
            if ((enoughQuestions && clearLead) || questionsAsked >= 9 || remainingUnansweredQuestions == 0) {
                return new GuessDecision(true, false, "CONSIDER", top, topContenders, entropy);
            }
        }

        // 3. Max questions reached or no more informative questions remain
        if (questionsAsked >= props.getMaxQuestionsPerSession() || remainingUnansweredQuestions == 0) {
            if (topProb >= 0.22) {
                return new GuessDecision(true, false, "BEST_EFFORT", top, topContenders, entropy);
            } else {
                return new GuessDecision(false, true, "LOW_CONFIDENCE_FALLBACK", top, topContenders, entropy);
            }
        }

        return new GuessDecision(false, false, "CONTINUE", top, topContenders, entropy);
    }

    private double computeAttributeCoverage(Long attributeId, List<CandidateProfile> activeCandidates, Map<Long, Double> posteriors) {
        double coveredMass = 0.0;
        for (CandidateProfile c : activeCandidates) {
            double p = posteriors.getOrDefault(c.candidateId(), 0.0);
            AttributeEntry entry = c.attributes() != null ? c.attributes().get(attributeId) : null;
            if (entry != null && entry.confidence() >= 0.5) {
                coveredMass += p * entry.confidence();
            }
        }
        return Math.clamp(coveredMass, 0.0, 1.0);
    }

    private double estimateUserAnswerProbability(AnswerType ansType, AttributeEntry entry) {
        if (entry == null || entry.confidence() < 0.20) {
            return switch (ansType) {
                case YES -> 0.15;
                case PROBABLY -> 0.20;
                case DONT_KNOW -> 0.30;
                case PROBABLY_NOT -> 0.20;
                case NO -> 0.15;
            };
        }
        double v = entry.value();
        if (v >= 0.85) {
            return switch (ansType) {
                case YES -> 0.76;
                case PROBABLY -> 0.16;
                case DONT_KNOW -> 0.04;
                case PROBABLY_NOT -> 0.02;
                case NO -> 0.02;
            };
        } else if (v >= 0.60) {
            return switch (ansType) {
                case YES -> 0.30;
                case PROBABLY -> 0.48;
                case DONT_KNOW -> 0.14;
                case PROBABLY_NOT -> 0.05;
                case NO -> 0.03;
            };
        } else if (v > 0.40) {
            return switch (ansType) {
                case YES -> 0.15;
                case PROBABLY -> 0.20;
                case DONT_KNOW -> 0.30;
                case PROBABLY_NOT -> 0.20;
                case NO -> 0.15;
            };
        } else if (v > 0.15) {
            return switch (ansType) {
                case YES -> 0.03;
                case PROBABLY -> 0.05;
                case DONT_KNOW -> 0.14;
                case PROBABLY_NOT -> 0.48;
                case NO -> 0.30;
            };
        } else {
            return switch (ansType) {
                case YES -> 0.02;
                case PROBABLY -> 0.02;
                case DONT_KNOW -> 0.04;
                case PROBABLY_NOT -> 0.16;
                case NO -> 0.76;
            };
        }
    }
}
