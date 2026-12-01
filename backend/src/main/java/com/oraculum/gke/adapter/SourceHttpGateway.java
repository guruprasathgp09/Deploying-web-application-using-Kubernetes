package com.oraculum.gke.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.oraculum.gke.model.DataSourceConfig;
import com.oraculum.gke.repository.DataSourceConfigRepository;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Component;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.Instant;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

@Component
@RequiredArgsConstructor
@Slf4j
public class SourceHttpGateway {

    private static final String USER_AGENT = "OraculumGlobalKnowledgeEngine/1.0 (https://oraculum.ai; contact@oraculum.ai; educational-game-research)";

    private final DataSourceConfigRepository dataSourceRepository;
    private final ObjectMapper objectMapper;

    private final HttpClient httpClient = HttpClient.newBuilder()
            .connectTimeout(Duration.ofSeconds(8))
            .followRedirects(HttpClient.Redirect.NORMAL)
            .build();

    private record CacheEntry(String body, Instant expiresAt) {}
    private final Map<String, CacheEntry> responseCache = new ConcurrentHashMap<>();

    public Optional<JsonNode> getJson(String sourceCode, String url) {
        Optional<String> raw = getRaw(sourceCode, url);
        if (raw.isEmpty()) {
            return Optional.empty();
        }
        try {
            return Optional.of(objectMapper.readTree(raw.get()));
        } catch (Exception e) {
            log.warn("Failed to parse JSON from {} ({}): {}", sourceCode, url, e.getMessage());
            return Optional.empty();
        }
    }

    public Optional<String> getRaw(String sourceCode, String url) {
        CacheEntry cached = responseCache.get(url);
        if (cached != null && cached.expiresAt().isAfter(Instant.now())) {
            return Optional.of(cached.body());
        }

        Optional<DataSourceConfig> sourceOpt = dataSourceRepository.findByCode(sourceCode);
        if (sourceOpt.isPresent()) {
            DataSourceConfig cfg = sourceOpt.get();
            if (!cfg.isEnabled()) {
                log.debug("Data source {} is disabled; skipping request to {}", sourceCode, url);
                return Optional.empty();
            }
            if (cfg.getRequestsToday() >= cfg.getDailyQuota()) {
                log.warn("Daily quota reached for source {}", sourceCode);
                return Optional.empty();
            }
        }

        try {
            HttpRequest request = HttpRequest.newBuilder()
                    .uri(URI.create(url))
                    .timeout(Duration.ofSeconds(10))
                    .header("User-Agent", USER_AGENT)
                    .header("Accept", "application/json")
                    .GET()
                    .build();

            HttpResponse<String> response = httpClient.send(request, HttpResponse.BodyHandlers.ofString());
            recordSourceTelemetry(sourceCode, response.statusCode() >= 200 && response.statusCode() < 300);

            if (response.statusCode() >= 200 && response.statusCode() < 300 && response.body() != null) {
                responseCache.put(url, new CacheEntry(response.body(), Instant.now().plus(Duration.ofMinutes(30))));
                return Optional.of(response.body());
            } else {
                log.warn("HTTP {} from source {} for URL {}", response.statusCode(), sourceCode, url);
                return Optional.empty();
            }
        } catch (Exception e) {
            recordSourceTelemetry(sourceCode, false);
            log.warn("Network request failed for source {} ({}): {}", sourceCode, url, e.getMessage());
            return Optional.empty();
        }
    }

    private void recordSourceTelemetry(String sourceCode, boolean success) {
        try {
            dataSourceRepository.findByCode(sourceCode).ifPresent(cfg -> {
                cfg.setRequestsToday(cfg.getRequestsToday() + 1);
                cfg.setTotalRequests(cfg.getTotalRequests() + 1);
                if (!success) {
                    cfg.setFailedRequests(cfg.getFailedRequests() + 1);
                }
                cfg.setLastSyncAt(Instant.now());
                dataSourceRepository.save(cfg);
            });
        } catch (Exception ignored) {}
    }
}
