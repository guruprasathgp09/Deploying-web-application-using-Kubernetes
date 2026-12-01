package com.oraculum;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.dto.AdminDtos.AuthResponse;
import com.oraculum.dto.AdminDtos.CsvImportRequest;
import com.oraculum.dto.AdminDtos.LoginRequest;
import com.oraculum.dto.CatalogDtos.CreateCandidateRequest;
import com.oraculum.dto.GameDtos.*;
import com.oraculum.model.AnswerType;
import com.oraculum.model.SessionStatus;
import com.oraculum.repository.CandidateRepository;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.MvcResult;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.Callable;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@ActiveProfiles("test")
class OraculumIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private CandidateRepository candidateRepository;

    @Test
    @DisplayName("1. Seed dataset contains over 100 diverse verified candidates across all categories")
    void testSeedDatasetSizeAndDiversity() throws Exception {
        long verifiedCount = candidateRepository.countByVerifiedTrue();
        assertThat(verifiedCount).isGreaterThanOrEqualTo(100L);

        mockMvc.perform(get("/api/categories"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(12));

        mockMvc.perform(get("/api/statistics"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.totalVerifiedCandidates").isNumber());
    }

    @Test
    @DisplayName("2. Complete game session flow updates probabilities, avoids duplicate questions, and handles reject/confirm")
    void testCompleteGameFlowAndDuplicatePrevention() throws Exception {
        // Start game in Superheroes category
        StartGameRequest startReq = new StartGameRequest(null, "superheroes");
        MvcResult startRes = mockMvc.perform(post("/api/game/start")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(startReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.sessionId").isNotEmpty())
                .andExpect(jsonPath("$.nextQuestion.questionId").isNumber())
                .andReturn();

        GameStateResponse state = objectMapper.readValue(startRes.getResponse().getContentAsString(), GameStateResponse.class);
        String sessionId = state.sessionId();
        Set<Long> askedQuestions = new HashSet<>();

        // Answer first question
        Long firstQuestionId = state.nextQuestion().questionId();
        askedQuestions.add(firstQuestionId);

        AnswerRequest ans1 = new AnswerRequest(firstQuestionId, AnswerType.YES);
        MvcResult ansRes1 = mockMvc.perform(post("/api/game/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ans1)))
                .andExpect(status().isOk())
                .andReturn();

        state = objectMapper.readValue(ansRes1.getResponse().getContentAsString(), GameStateResponse.class);
        assertThat(state.questionCount()).isEqualTo(1);

        // Attempt to answer the same question again -> must return 409 CONFLICT
        mockMvc.perform(post("/api/game/" + sessionId + "/answer")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(ans1)))
                .andExpect(status().isConflict());

        // Continue answering questions until readyToGuess
        int safetyCounter = 0;
        while (!state.readyToGuess() && state.nextQuestion() != null && safetyCounter < 15) {
            safetyCounter++;
            Long qId = state.nextQuestion().questionId();
            assertThat(askedQuestions).doesNotContain(qId);
            askedQuestions.add(qId);

            AnswerRequest req = new AnswerRequest(qId, AnswerType.YES);
            MvcResult res = mockMvc.perform(post("/api/game/" + sessionId + "/answer")
                            .contentType(MediaType.APPLICATION_JSON)
                            .content(objectMapper.writeValueAsString(req)))
                    .andExpect(status().isOk())
                    .andReturn();
            state = objectMapper.readValue(res.getResponse().getContentAsString(), GameStateResponse.class);
        }

        assertThat(state.topPrediction()).isNotNull();

        // Test rejecting a guess first
        Long firstGuessedCandidateId = state.topPrediction().id();
        MvcResult rejectRes = mockMvc.perform(post("/api/game/" + sessionId + "/reject")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new RejectGuessRequest(firstGuessedCandidateId))))
                .andExpect(status().isOk())
                .andReturn();
        GameStateResponse afterReject = objectMapper.readValue(rejectRes.getResponse().getContentAsString(), GameStateResponse.class);
        assertThat(afterReject.topPrediction().id()).isNotEqualTo(firstGuessedCandidateId);

        // Confirm the next candidate
        MvcResult confirmRes = mockMvc.perform(post("/api/game/" + sessionId + "/confirm")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new ConfirmGuessRequest(afterReject.topPrediction().id(), 5, "Great guess!"))))
                .andExpect(status().isOk())
                .andReturn();
        GameStateResponse finalState = objectMapper.readValue(confirmRes.getResponse().getContentAsString(), GameStateResponse.class);
        assertThat(finalState.status()).isEqualTo(SessionStatus.WON);
    }

    @Test
    @DisplayName("3. Concurrent game sessions operate independently without cross-session interference")
    void testConcurrentGameSessions() throws Exception {
        int numConcurrent = 8;
        ExecutorService executor = Executors.newFixedThreadPool(numConcurrent);
        List<Callable<String>> tasks = new ArrayList<>();

        for (int i = 0; i < numConcurrent; i++) {
            final String categorySlug = (i % 2 == 0) ? "animals" : "vehicles";
            tasks.add(() -> {
                MvcResult startRes = mockMvc.perform(post("/api/game/start")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new StartGameRequest(null, categorySlug))))
                        .andExpect(status().isOk())
                        .andReturn();
                GameStateResponse s = objectMapper.readValue(startRes.getResponse().getContentAsString(), GameStateResponse.class);
                Long qId = s.nextQuestion().questionId();
                mockMvc.perform(post("/api/game/" + s.sessionId() + "/answer")
                                .contentType(MediaType.APPLICATION_JSON)
                                .content(objectMapper.writeValueAsString(new AnswerRequest(qId, AnswerType.YES))))
                        .andExpect(status().isOk())
                        .andExpect(jsonPath("$.questionCount").value(1))
                        .andExpect(jsonPath("$.categorySlug").value(categorySlug));
                return s.sessionId();
            });
        }

        List<Future<String>> futures = executor.invokeAll(tasks);
        Set<String> sessionIds = new HashSet<>();
        for (Future<String> f : futures) {
            sessionIds.add(f.get());
        }
        executor.shutdown();
        assertThat(sessionIds).hasSize(numConcurrent);
    }

    @Test
    @DisplayName("4. API Validation & Admin RBAC Security enforcement")
    void testApiValidationAndAdminPermissions() throws Exception {
        // Invalid candidate submission payload -> 400 Bad Request
        CreateCandidateRequest invalidCandidate = new CreateCandidateRequest("", null, "short", null, null, null, null);
        mockMvc.perform(post("/api/candidates")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(invalidCandidate)))
                .andExpect(status().isBadRequest());

        // Anonymous access to /api/admin/dashboard -> 403 Forbidden
        mockMvc.perform(get("/api/admin/dashboard"))
                .andExpect(status().isForbidden());

        // Login as Admin -> 200 OK with JWT token
        LoginRequest loginReq = new LoginRequest("admin", "Admin@Oraculum2026!");
        MvcResult loginRes = mockMvc.perform(post("/api/auth/login")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(loginReq)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.token").isNotEmpty())
                .andReturn();

        AuthResponse auth = objectMapper.readValue(loginRes.getResponse().getContentAsString(), AuthResponse.class);
        String bearer = "Bearer " + auth.token();

        // Admin dashboard access with valid JWT -> 200 OK
        mockMvc.perform(get("/api/admin/dashboard")
                        .header("Authorization", bearer))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.publicStats.totalVerifiedCandidates").isNumber());

        // Admin CSV bulk import test
        String csv = "name,category_slug,description,image_url,popularity_score,attributes\n" +
                "Optimus Prime,movies,Leader of the Autobots from Cybertron transforming into a semi-truck.,https://api.dicebear.com/9.x/bottts-neutral/svg?seed=Optimus,92,is_fictional=1.0;from_movie=1.0;is_alien_nonhuman_origin=1.0;is_vehicle_transport=0.75";
        mockMvc.perform(post("/api/admin/candidates/import-csv")
                        .header("Authorization", bearer)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(new CsvImportRequest(csv))))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.createdCandidates").value(1));
    }
}
