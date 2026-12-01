package com.oraculum.gke;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.dto.AdminDtos.AuthResponse;
import com.oraculum.dto.AdminDtos.LoginRequest;
import com.oraculum.gke.adapter.DiscoveredEntityPayload;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.LicensedImagePayload;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.RelatedEntityRef;
import com.oraculum.gke.model.EntityAttribute;
import com.oraculum.gke.model.KnowledgeEntity;
import com.oraculum.gke.repository.EntityAttributeRepository;
import com.oraculum.gke.repository.EntityDuplicateRepository;
import com.oraculum.gke.repository.KnowledgeEntityRepository;
import com.oraculum.gke.repository.VerificationQueueRepository;
import com.oraculum.gke.service.GlobalKnowledgeIngestionService;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class GlobalKnowledgeEngineTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private GlobalKnowledgeIngestionService ingestionService;

    @Autowired
    private KnowledgeEntityRepository entityRepository;

    @Autowired
    private EntityAttributeRepository entityAttributeRepository;

    @Autowired
    private EntityDuplicateRepository duplicateRepository;

    @Autowired
    private VerificationQueueRepository verificationQueueRepository;

    @Test
    @DisplayName("1. Idempotent ingestion, deterministic attribute extraction, and UNKNOWN vs FALSE preservation")
    void testIdempotentIngestionAndAttributeExtraction() {
        long initialCount = entityRepository.count();

        DiscoveredEntityPayload rajiniPayload = new DiscoveredEntityPayload(
                "WIKIDATA",
                "Q352416",
                "https://www.wikidata.org/wiki/Q352416",
                "Rajinikanth",
                List.of("Shivaji Rao Gaikwad", "Superstar Rajinikanth"),
                "Indian actor predominantly working in Tamil cinema (Kollywood)",
                "Rajinikanth is an Indian actor who works mainly in Tamil cinema and is regarded as one of the most popular actors in South Indian cinema history.",
                "movies",
                "indian-tamil-cinema",
                "1950-12-12",
                null,
                "India",
                "Actor",
                "Tamil Cinema",
                Map.of(
                        "instance_of", List.of("human"),
                        "gender", List.of("male"),
                        "occupation", List.of("actor"),
                        "country", List.of("India")
                ),
                List.of(new RelatedEntityRef("Q11424", "Tamil cinema", "WORK_FIELD")),
                new LicensedImagePayload(
                        "https://commons.wikimedia.org/wiki/Special:FilePath/Rajinikanth.jpg",
                        "https://commons.wikimedia.org/wiki/Special:FilePath/Rajinikanth.jpg",
                        "WIKIMEDIA_COMMONS",
                        "Wikimedia Contributor",
                        "CC BY-SA 4.0",
                        "Rajinikanth via Wikimedia Commons",
                        400,
                        500,
                        "PERMITTED"
                ),
                "CC0 1.0",
                "Wikidata Q352416"
        );

        KnowledgeEntity saved1 = ingestionService.ingestSinglePayload(rajiniPayload, null);
        assertThat(saved1.getId()).isNotNull();
        assertThat(saved1.getCandidate()).isNotNull(); // Linked to playable game Candidate!
        assertThat(entityRepository.count()).isEqualTo(initialCount + 1);

        // Re-ingesting the exact same externalId must be idempotent (no duplicate entity created!)
        KnowledgeEntity saved2 = ingestionService.ingestSinglePayload(rajiniPayload, null);
        assertThat(saved2.getId()).isEqualTo(saved1.getId());
        assertThat(entityRepository.count()).isEqualTo(initialCount + 1);

        // Verify extracted attributes
        List<EntityAttribute> attrs = entityAttributeRepository.findByEntityIdWithAttribute(saved1.getId());
        Map<String, EntityAttribute> byCode = attrs.stream()
                .collect(java.util.stream.Collectors.toMap(a -> a.getAttribute().getCode(), a -> a));

        assertThat(byCode.get("is_human").getTriStateValue()).isEqualTo("TRUE");
        assertThat(byCode.get("is_fictional").getTriStateValue()).isEqualTo("FALSE");
        assertThat(byCode.get("is_indian_origin").getTriStateValue()).isEqualTo("TRUE");
        assertThat(byCode.get("is_south_indian_cinema").getTriStateValue()).isEqualTo("TRUE");
        assertThat(byCode.get("is_actor_entertainer").getTriStateValue()).isEqualTo("TRUE");
        assertThat(byCode.get("is_alive_today").getTriStateValue()).isEqualTo("TRUE");

        // Verify unstated attributes (e.g., wears_cape) are NOT fabricated as FALSE
        assertThat(byCode).doesNotContainKey("wears_cape");
    }

    @Test
    @DisplayName("2. Homonym protection & conflicting source provenance detection")
    void testHomonymProtectionAndConflictProvenance() {
        // Entity 1: "Mercury" the planet/place
        DiscoveredEntityPayload mercuryPlanet = new DiscoveredEntityPayload(
                "WIKIDATA", "Q308", "https://www.wikidata.org/wiki/Q308",
                "Mercury", List.of(), "Smallest planet in the Solar System",
                "Mercury is the first planet from the Sun.", "geography-history", null,
                null, null, null, "Planet", null,
                Map.of("instance_of", List.of("planet")), List.of(), null, "CC0", "Wikidata Q308"
        );
        KnowledgeEntity e1 = ingestionService.ingestSinglePayload(mercuryPlanet, null);

        // Entity 2: "Mercury" the mythological Roman god (different category -> must NOT be merged!)
        DiscoveredEntityPayload mercuryGod = new DiscoveredEntityPayload(
                "WIKIDATA", "Q1150", "https://www.wikidata.org/wiki/Q1150",
                "Mercury", List.of(), "Roman god of commerce, communication and travelers in mythology",
                "Mercury is a major god in Roman religion and mythology.", "fictional-characters", "mythological-figures",
                null, null, "Ancient Rome", "Deity", "Roman Mythology",
                Map.of("instance_of", List.of("fictional deity")), List.of(), null, "CC0", "Wikidata Q1150"
        );
        KnowledgeEntity e2 = ingestionService.ingestSinglePayload(mercuryGod, null);

        assertThat(e2.getId()).isNotEqualTo(e1.getId());
        assertThat(duplicateRepository.countByStatus("PENDING")).isGreaterThanOrEqualTo(1L);
    }

    @Test
    @DisplayName("3. Unified search, entity dossier, and Admin GKE management APIs")
    void testGkeEndpointsAndAdminConsole() throws Exception {
        // Unified search
        mockMvc.perform(get("/api/gke/entities/search").param("q", "Spider-Man"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.items[0].primaryName").value("Spider-Man"));

        // Authenticate as Admin
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new LoginRequest("admin", "Admin@Oraculum2026!"))))
                .andExpect(status().isOk())
                .andReturn();
        AuthResponse auth = objectMapper.readValue(loginRes.getResponse().getContentAsString(), AuthResponse.class);
        String bearer = "Bearer " + auth.token();

        // GKE Admin Overview
        mockMvc.perform(get("/api/admin/gke/overview").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalEntities").isNumber())
                .andExpect(jsonPath("$.dataSources.length()").value(7));

        // Generate Data Quality Report
        mockMvc.perform(post("/api/admin/gke/quality-report").header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.averageQualityScore").isNumber());
    }
}
