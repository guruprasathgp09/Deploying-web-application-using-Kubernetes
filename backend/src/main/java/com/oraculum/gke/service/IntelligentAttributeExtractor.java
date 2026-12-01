package com.oraculum.gke.service;

import com.oraculum.gke.adapter.DiscoveredEntityPayload;
import com.oraculum.gke.model.*;
import com.oraculum.gke.repository.*;
import com.oraculum.model.Attribute;
import com.oraculum.model.Candidate;
import com.oraculum.model.CandidateAttribute;
import com.oraculum.repository.AttributeRepository;
import com.oraculum.repository.CandidateAttributeRepository;
import com.oraculum.repository.CandidateRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
@Slf4j
public class IntelligentAttributeExtractor {

    private final AttributeRepository attributeRepository;
    private final AttributeMappingRuleRepository mappingRuleRepository;
    private final EntityAttributeRepository entityAttributeRepository;
    private final SourceProvenanceRepository provenanceRepository;
    private final VerificationQueueRepository verificationQueueRepository;
    private final CandidateRepository candidateRepository;
    private final CandidateAttributeRepository candidateAttributeRepository;
    private final KnowledgeEntityRepository entityRepository;

    public record ExtractedTrait(
            String attributeCode,
            String triStateValue, // TRUE, FALSE, PARTIAL, UNKNOWN
            Double numericValue,  // null if UNKNOWN!
            double confidence,
            String evidence,
            String sourceCode,
            String extractionMethod
    ) {}

    /**
     * Extracts deterministic and template-driven attributes from a discovered entity payload,
     * persists EntityAttribute records (never converting UNKNOWN to FALSE), detects conflicts,
     * and synchronizes playable traits to the game's Candidate & CandidateAttribute tables.
     */
    @Transactional
    public int extractAndPersistAttributes(KnowledgeEntity entity, DiscoveredEntityPayload payload) {
        Map<String, Attribute> attrByCode = attributeRepository.findAll().stream()
                .collect(Collectors.toMap(Attribute::getCode, a -> a));

        Map<String, ExtractedTrait> extracted = new LinkedHashMap<>();
        String sourceCode = payload.sourceCode();

        // 1. Apply database-driven deterministic AttributeMappingRules
        List<AttributeMappingRule> rules = mappingRuleRepository.findAllActiveWithAttribute();
        Map<String, List<String>> props = payload.properties() != null ? payload.properties() : Collections.emptyMap();

        for (AttributeMappingRule rule : rules) {
            List<String> propVals = props.getOrDefault(rule.getExternalProperty(), Collections.emptyList());
            for (String pv : propVals) {
                boolean matched = "EXACT_MATCH".equalsIgnoreCase(rule.getMappingRuleType())
                        ? pv.equalsIgnoreCase(rule.getExternalValuePattern())
                        : pv.toLowerCase().contains(rule.getExternalValuePattern().toLowerCase());
                if (matched) {
                    String code = rule.getAttribute().getCode();
                    extracted.put(code, new ExtractedTrait(
                            code,
                            rule.getMappedTriState(),
                            rule.getMappedNumericValue(),
                            rule.getConfidenceScore(),
                            "Matched external property " + rule.getExternalProperty() + "=" + pv,
                            sourceCode,
                            "DETERMINISTIC_PROPERTY"
                    ));
                }
            }
        }

        // 2. Apply Category & Subcategory Domain Templates + Verified Metadata Rules
        String combinedText = ((payload.shortDescription() != null ? payload.shortDescription() : "") + " "
                + (payload.detailedDescription() != null ? payload.detailedDescription() : "") + " "
                + (payload.occupationOrType() != null ? payload.occupationOrType() : "") + " "
                + String.join(" ", props.values().stream().flatMap(Collection::stream).toList()))
                .toLowerCase();

        String catSlug = entity.getCategory().getSlug();

        // Domain ontology rules
        if ("celebrities".equals(catSlug) || "historical-figures".equals(catSlug) || containsWord(combinedText, "human", "actor", "actress", "singer", "politician", "scientist", "cricketer", "footballer", "director")) {
            if (!containsWord(combinedText, "fictional", "superhero", "anime character", "species")) {
                putTrait(extracted, "is_fictional", "FALSE", 0.0, 0.96, "Real-world person/biography", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_living_being", "TRUE", 1.0, 0.98, "Human person", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_human", "TRUE", 1.0, 0.98, "Human person", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_animal_creature", "FALSE", 0.0, 0.98, "Human person", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_vehicle_transport", "FALSE", 0.0, 0.99, "Human person", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_everyday_object", "FALSE", 0.0, 0.99, "Human person", sourceCode, "ONTOLOGY_RULE");
                putTrait(extracted, "is_place_or_monument", "FALSE", 0.0, 0.99, "Human person", sourceCode, "ONTOLOGY_RULE");
            }
        }

        if ("superheroes".equals(catSlug) || "anime".equals(catSlug) || "fictional-characters".equals(catSlug) || containsWord(combinedText, "fictional character", "superhero", "manga character", "anime character")) {
            putTrait(extracted, "is_fictional", "TRUE", 1.0, 0.97, "Fictional character domain", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_living_being", "TRUE", 1.0, 0.92, "Sentient character", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_vehicle_transport", "FALSE", 0.0, 0.98, "Character entity", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_everyday_object", "FALSE", 0.0, 0.98, "Character entity", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_place_or_monument", "FALSE", 0.0, 0.98, "Character entity", sourceCode, "ONTOLOGY_RULE");
        }

        if ("animals".equals(catSlug) || "GBIF".equals(sourceCode)) {
            putTrait(extracted, "is_animal_creature", "TRUE", 1.0, 0.99, "Biological organism/species", sourceCode, "TAXONOMY_RULE");
            putTrait(extracted, "is_living_being", "TRUE", 1.0, 0.99, "Biological organism", sourceCode, "TAXONOMY_RULE");
            putTrait(extracted, "is_human", "FALSE", 0.0, 0.99, "Non-human species", sourceCode, "TAXONOMY_RULE");
            putTrait(extracted, "is_fictional", "FALSE", 0.0, 0.99, "Real biological species", sourceCode, "TAXONOMY_RULE");
            putTrait(extracted, "is_vehicle_transport", "FALSE", 0.0, 0.99, "Biological species", sourceCode, "TAXONOMY_RULE");
            putTrait(extracted, "is_everyday_object", "FALSE", 0.0, 0.99, "Biological species", sourceCode, "TAXONOMY_RULE");

            List<String> taxClasses = props.getOrDefault("class", Collections.emptyList());
            if (taxClasses.stream().anyMatch(c -> c.equalsIgnoreCase("Mammalia")) || containsWord(combinedText, "mammal")) {
                putTrait(extracted, "is_mammal", "TRUE", 1.0, 0.99, "Taxonomic class Mammalia", sourceCode, "TAXONOMY_RULE");
            } else if (!taxClasses.isEmpty()) {
                putTrait(extracted, "is_mammal", "FALSE", 0.0, 0.98, "Taxonomic class " + taxClasses.get(0), sourceCode, "TAXONOMY_RULE");
            }
            if (taxClasses.stream().anyMatch(c -> c.equalsIgnoreCase("Aves")) || containsWord(combinedText, "bird", "eagle", "owl", "peafowl", "falcon")) {
                putTrait(extracted, "can_fly", "TRUE", 1.0, 0.90, "Avian species", sourceCode, "TAXONOMY_RULE");
            }
            if (containsWord(combinedText, "marine", "whale", "shark", "dolphin", "fish", "ocean", "aquatic")) {
                putTrait(extracted, "lives_in_water", "TRUE", 1.0, 0.95, "Marine/aquatic habitat", sourceCode, "TAXONOMY_RULE");
            }
            if (containsWord(combinedText, "predator", "carnivore", "tiger", "lion", "leopard", "shark", "cobra", "eagle")) {
                putTrait(extracted, "is_predator_carnivore", "TRUE", 1.0, 0.94, "Predatory/carnivorous species", sourceCode, "TAXONOMY_RULE");
            }
        }

        if ("vehicles".equals(catSlug) || containsWord(combinedText, "automobile", "sports car", "motorcycle", "airliner", "aircraft", "spacecraft", "locomotive")) {
            putTrait(extracted, "is_vehicle_transport", "TRUE", 1.0, 0.98, "Vehicle / transport craft", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_living_being", "FALSE", 0.0, 0.99, "Inanimate vehicle", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_human", "FALSE", 0.0, 0.99, "Inanimate vehicle", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_fictional", "FALSE", 0.0, 0.98, "Real-world vehicle", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "uses_electricity_electronics", "TRUE", 1.0, 0.92, "Powered craft/vehicle", sourceCode, "ONTOLOGY_RULE");
            if (containsWord(combinedText, "car", "automobile", "motorcycle", "train", "bicycle", "truck")) {
                putTrait(extracted, "has_wheels", "TRUE", 1.0, 0.96, "Wheeled land transport", sourceCode, "ONTOLOGY_RULE");
            }
            if (containsWord(combinedText, "aircraft", "airliner", "airplane", "helicopter", "rocket", "spacecraft", "concorde")) {
                putTrait(extracted, "can_fly", "TRUE", 1.0, 0.97, "Aerospace craft", sourceCode, "ONTOLOGY_RULE");
            }
        }

        if ("geography-history".equals(catSlug) || containsWord(combinedText, "monument", "mausoleum", "temple", "mountain", "river", "capital city", "sovereign state", "world heritage")) {
            putTrait(extracted, "is_place_or_monument", "TRUE", 1.0, 0.98, "Geographical place or monument", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_living_being", "FALSE", 0.0, 0.99, "Geographical entity", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_human", "FALSE", 0.0, 0.99, "Geographical entity", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_fictional", "FALSE", 0.0, 0.99, "Real-world location", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_large_giant_scale", "TRUE", 1.0, 0.95, "Large landmark/geographic scale", sourceCode, "ONTOLOGY_RULE");
            if (containsWord(combinedText, "country", "sovereign state", "capital city", "metropolis", "nation")) {
                putTrait(extracted, "is_country_or_city", "TRUE", 1.0, 0.96, "Country or city", sourceCode, "ONTOLOGY_RULE");
            }
            if (containsWord(combinedText, "mountain", "peak", "himalaya", "river", "ocean", "island")) {
                putTrait(extracted, "is_natural_landmark", "TRUE", 1.0, 0.96, "Natural geographic landmark", sourceCode, "ONTOLOGY_RULE");
            }
        }

        if ("OPEN_LIBRARY".equals(sourceCode) || containsWord(combinedText, "literary work", "novel by", "book by", "epic poem")) {
            putTrait(extracted, "is_book_or_literature", "TRUE", 1.0, 0.98, "Book or literary work", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_living_being", "FALSE", 0.0, 0.99, "Written publication", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_human", "FALSE", 0.0, 0.99, "Written publication", sourceCode, "ONTOLOGY_RULE");
        }

        if (containsWord(combinedText, "dish", "cuisine", "rice dish", "curry", "beverage", "delicacy", "biryani", "dosa")) {
            putTrait(extracted, "is_food_or_cuisine", "TRUE", 1.0, 0.97, "Culinary dish or food", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_musical_or_kitchen", "TRUE", 1.0, 0.95, "Food/kitchen association", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_living_being", "FALSE", 0.0, 0.99, "Food item", sourceCode, "ONTOLOGY_RULE");
            putTrait(extracted, "is_human", "FALSE", 0.0, 0.99, "Food item", sourceCode, "ONTOLOGY_RULE");
        }

        // Specific semantic traits from verified description/claims
        if (containsWord(combinedText, "india", "indian", "tamil", "malayalam", "telugu", "hindi", "kannada", "mumbai", "chennai", "kerala", "hyderabad", "bengal", "delhi")) {
            putTrait(extracted, "is_indian_origin", "TRUE", 1.0, 0.96, "Indian origin/association in source record", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "tamil cinema", "tamil film", "kollywood", "malayalam cinema", "malayalam film", "mollywood", "telugu cinema", "telugu film", "tollywood", "kannada cinema")) {
            putTrait(extracted, "is_south_indian_cinema", "TRUE", 1.0, 0.97, "South Indian cinema association", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "from_movie", "TRUE", 1.0, 0.96, "Cinema association", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "is_indian_origin", "TRUE", 1.0, 0.97, "South Indian cinema", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "south korea", "korean", "k-drama", "k-pop", "seoul")) {
            putTrait(extracted, "is_korean_or_east_asian", "TRUE", 1.0, 0.95, "Korean/East Asian association", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "japan", "japanese", "tokyo", "anime", "manga")) {
            putTrait(extracted, "associated_with_japan", "TRUE", 1.0, 0.96, "Japanese origin/association", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "cricket", "cricketer", "ipl", "test cricket", "wicket", "batsman", "bowler")) {
            putTrait(extracted, "is_cricket_related", "TRUE", 1.0, 0.98, "Cricket sport association", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "is_athlete_sports", "TRUE", 1.0, 0.98, "Cricket athlete", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "footballer", "basketball", "tennis", "formula one", "olympic", "grand slam", "athlete")) {
            putTrait(extracted, "is_athlete_sports", "TRUE", 1.0, 0.96, "Professional sports figure", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "actor", "actress", "filmmaker", "film director")) {
            putTrait(extracted, "is_actor_entertainer", "TRUE", 1.0, 0.95, "Film/entertainment profession", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "from_movie", "TRUE", 1.0, 0.92, "Cinema profession", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "composer", "singer", "musician", "songwriter", "vocalist")) {
            putTrait(extracted, "is_artist_musician", "TRUE", 1.0, 0.96, "Music profession", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "physicist", "mathematician", "scientist", "chemist", "astronomer", "inventor")) {
            putTrait(extracted, "is_scientist_inventor", "TRUE", 1.0, 0.97, "Scientific/mathematical field", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "is_detective_genius", "TRUE", 1.0, 0.90, "Scientific genius", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "emperor", "king", "queen", "monarch", "dynasty", "chola", "maratha", "maurya", "prince", "princess")) {
            putTrait(extracted, "is_royal_noble", "TRUE", 1.0, 0.95, "Royal or imperial title", sourceCode, "SEMANTIC_EXTRACTOR");
            putTrait(extracted, "is_leader_ruler", "TRUE", 1.0, 0.95, "Ruler/monarch", sourceCode, "SEMANTIC_EXTRACTOR");
        }
        if (containsWord(combinedText, "mythology", "hinduism", "greek mythology", "norse mythology", "deity", "avatar", "folklore", "mahabharata", "ramayana")) {
            putTrait(extracted, "is_mythological_folklore", "TRUE", 1.0, 0.96, "Mythological or epic origin", sourceCode, "SEMANTIC_EXTRACTOR");
        }

        // Birth/Death Dates -> Alive / Historical Figure
        if (payload.dissolutionOrDeathDate() != null && !payload.dissolutionOrDeathDate().isBlank()) {
            putTrait(extracted, "is_alive_today", "FALSE", 0.0, 0.99, "Death date recorded: " + payload.dissolutionOrDeathDate(), sourceCode, "DETERMINISTIC_PROPERTY");
            putTrait(extracted, "is_historical_figure", "TRUE", 1.0, 0.92, "Deceased historical person", sourceCode, "DETERMINISTIC_PROPERTY");
        } else if (payload.inceptionOrBirthDate() != null && extracted.containsKey("is_human")
                && "TRUE".equals(extracted.get("is_human").triStateValue())) {
            int year = parseYear(payload.inceptionOrBirthDate());
            if (year >= 1930) {
                putTrait(extracted, "is_alive_today", "TRUE", 1.0, 0.92, "Born " + year + " with no death date", sourceCode, "DETERMINISTIC_PROPERTY");
            } else if (year > 0 && year < 1900) {
                putTrait(extracted, "lived_before_1900", "TRUE", 1.0, 0.98, "Born in year " + year, sourceCode, "DETERMINISTIC_PROPERTY");
                putTrait(extracted, "is_historical_figure", "TRUE", 1.0, 0.98, "Lived before 1900", sourceCode, "DETERMINISTIC_PROPERTY");
                putTrait(extracted, "is_alive_today", "FALSE", 0.0, 0.99, "Lived before 1900", sourceCode, "DETERMINISTIC_PROPERTY");
            }
        }

        // 3. Persist extracted traits and detect conflicts with existing EntityAttributes
        int savedCount = 0;
        for (ExtractedTrait trait : extracted.values()) {
            Attribute attr = attrByCode.get(trait.attributeCode());
            if (attr == null) continue;

            Optional<EntityAttribute> existingOpt = entityAttributeRepository
                    .findByEntityIdAndAttributeId(entity.getId(), attr.getId());

            if (existingOpt.isPresent()) {
                EntityAttribute existing = existingOpt.get();
                // Check for conflicting assertion between different sources
                if (!existing.getTriStateValue().equals("UNKNOWN")
                        && !trait.triStateValue().equals("UNKNOWN")
                        && !existing.getTriStateValue().equals(trait.triStateValue())
                        && !existing.getSourceCode().equals(trait.sourceCode())) {

                    existing.setVerificationStatus("CONFLICTING");
                    entityAttributeRepository.save(existing);

                    provenanceRepository.save(SourceProvenance.builder()
                            .entity(entity)
                            .fieldName("attribute:" + attr.getCode())
                            .fieldValue(trait.triStateValue() + " (" + trait.evidence() + ")")
                            .sourceCode(trait.sourceCode())
                            .sourceUrl(payload.sourceUrl())
                            .confidence(trait.confidence())
                            .conflicting(true)
                            .conflictGroupId("attr-" + entity.getId() + "-" + attr.getId())
                            .build());

                    verificationQueueRepository.save(VerificationQueueItem.builder()
                            .entity(entity)
                            .issueType("CONFLICTING_ATTRIBUTE")
                            .fieldOrAttribute(attr.getCode())
                            .detailsJson(String.format("{\"existing\":\"%s (%s)\",\"incoming\":\"%s (%s)\"}",
                                    existing.getTriStateValue(), existing.getSourceCode(),
                                    trait.triStateValue(), trait.sourceCode()))
                            .status("PENDING")
                            .build());
                    continue;
                }

                // Update if higher confidence
                if (trait.confidence() >= existing.getConfidenceScore()) {
                    existing.setTriStateValue(trait.triStateValue());
                    existing.setNumericValue(trait.numericValue());
                    existing.setConfidenceScore(trait.confidence());
                    existing.setEvidenceText(trait.evidence());
                    existing.setSourceCode(trait.sourceCode());
                    existing.setExtractionMethod(trait.extractionMethod());
                    entityAttributeRepository.save(existing);
                    savedCount++;
                }
            } else {
                EntityAttribute ea = EntityAttribute.builder()
                        .entity(entity)
                        .attribute(attr)
                        .triStateValue(trait.triStateValue())
                        .numericValue(trait.numericValue())
                        .confidenceScore(trait.confidence())
                        .evidenceText(trait.evidence())
                        .sourceCode(trait.sourceCode())
                        .extractionMethod(trait.extractionMethod())
                        .verificationStatus(trait.confidence() >= 0.90 ? "VERIFIED" : "INFERRED")
                        .build();
                entityAttributeRepository.save(ea);
                savedCount++;
            }
        }

        // 4. Synchronize with playable Game Candidate & CandidateAttribute tables
        syncEntityToGameCandidate(entity);

        return savedCount;
    }

    /**
     * Bridges a KnowledgeEntity and its verified EntityAttributes into the game's Candidate
     * and CandidateAttribute tables. Unknown attributes are NOT stored as 0.0 (FALSE);
     * they are omitted so the Bayesian engine treats them as unknown (0.5 value, 0.0 confidence).
     */
    @Transactional
    public Candidate syncEntityToGameCandidate(KnowledgeEntity entity) {
        Candidate candidate = entity.getCandidate();
        if (candidate == null) {
            candidate = candidateRepository.findBySlug(entity.getCanonicalSlug()).orElse(null);
        }

        String defaultImg = "https://api.dicebear.com/9.x/bottts-neutral/svg?seed="
                + entity.getPrimaryName().replaceAll("\\s+", "");

        if (candidate == null) {
            candidate = Candidate.builder()
                    .name(entity.getPrimaryName())
                    .slug(entity.getCanonicalSlug())
                    .category(entity.getCategory())
                    .description(entity.getShortDescription())
                    .imageUrl(entity.getPrimaryImageUrl() != null ? entity.getPrimaryImageUrl() : defaultImg)
                    .popularityScore(Math.clamp(entity.getDataQualityScore(), 55.0, 95.0))
                    .verified(!"REJECTED".equalsIgnoreCase(entity.getQualityStatus()))
                    .build();
            candidate = candidateRepository.save(candidate);
            entity.setCandidate(candidate);
            entityRepository.save(entity);
        } else {
            if (entity.getPrimaryImageUrl() != null && !entity.getPrimaryImageUrl().isBlank()) {
                candidate.setImageUrl(entity.getPrimaryImageUrl());
            }
            candidate.setDescription(entity.getShortDescription());
            candidate = candidateRepository.save(candidate);
        }

        List<EntityAttribute> entityAttrs = entityAttributeRepository.findByEntityIdWithAttribute(entity.getId());
        for (EntityAttribute ea : entityAttrs) {
            // CRITICAL RULE: Represent unknown attributes as UNKNOWN, not FALSE.
            if ("UNKNOWN".equalsIgnoreCase(ea.getTriStateValue()) || ea.getNumericValue() == null) {
                continue;
            }
            Candidate finalCand = candidate;
            CandidateAttribute ca = candidateAttributeRepository
                    .findByCandidateIdAndAttributeId(candidate.getId(), ea.getAttribute().getId())
                    .orElseGet(() -> CandidateAttribute.builder()
                            .candidate(finalCand)
                            .attribute(ea.getAttribute())
                            .sampleCount(3)
                            .build());
            ca.setAttributeValue(ea.getNumericValue());
            ca.setConfidence(ea.getConfidenceScore());
            candidateAttributeRepository.save(ca);
        }

        return candidate;
    }

    private void putTrait(
            Map<String, ExtractedTrait> map,
            String code,
            String triState,
            Double numVal,
            double conf,
            String evidence,
            String source,
            String method) {
        ExtractedTrait current = map.get(code);
        if (current == null || conf > current.confidence()) {
            map.put(code, new ExtractedTrait(code, triState, numVal, conf, evidence, source, method));
        }
    }

    private boolean containsWord(String text, String... keywords) {
        for (String kw : keywords) {
            if (text.contains(kw.toLowerCase())) return true;
        }
        return false;
    }

    private int parseYear(String dateStr) {
        if (dateStr == null || dateStr.length() < 4) return 0;
        try {
            return Integer.parseInt(dateStr.substring(0, 4));
        } catch (NumberFormatException e) {
            return 0;
        }
    }
}
