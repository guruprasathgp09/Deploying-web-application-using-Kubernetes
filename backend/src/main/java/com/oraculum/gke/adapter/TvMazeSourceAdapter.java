package com.oraculum.gke.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.LicensedImagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@RequiredArgsConstructor
public class TvMazeSourceAdapter implements KnowledgeSourceAdapter {

    private final SourceHttpGateway httpGateway;

    @Override
    public String getSourceCode() {
        return "TVMAZE";
    }

    @Override
    public List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        int safeLimit = Math.clamp(limit, 1, 10);
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = "https://api.tvmaze.com/search/shows?q=" + encoded;

        Optional<JsonNode> rootOpt = httpGateway.getJson(getSourceCode(), url);
        if (rootOpt.isEmpty() || !rootOpt.get().isArray()) {
            return Collections.emptyList();
        }

        List<DiscoveredEntityPayload> results = new ArrayList<>();
        for (JsonNode entry : rootOpt.get()) {
            if (results.size() >= safeLimit) break;
            JsonNode show = entry.path("show");
            parseShowNode(show, categorySlugHint).ifPresent(results::add);
        }
        return results;
    }

    @Override
    public Optional<DiscoveredEntityPayload> fetchEntityById(String externalId) {
        String cleanId = externalId.replace("tvmaze:", "").trim();
        String url = "https://api.tvmaze.com/shows/" + cleanId;
        Optional<JsonNode> showOpt = httpGateway.getJson(getSourceCode(), url);
        return showOpt.flatMap(n -> parseShowNode(n, "movies"));
    }

    @Override
    public List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit) {
        List<String> queries = List.of("Breaking Bad", "Stranger Things", "Avatar", "One Piece", "Sherlock", "Squid Game");
        String q = queries.get(Math.abs(offset) % queries.size());
        return searchEntities(q, categorySlug != null ? categorySlug : "movies", limit);
    }

    private Optional<DiscoveredEntityPayload> parseShowNode(JsonNode show, String categorySlugHint) {
        if (show == null || show.isMissingNode()) return Optional.empty();
        long id = show.path("id").asLong(0);
        String name = show.path("name").asText("");
        if (id == 0 || name.isEmpty()) return Optional.empty();

        String rawSummary = show.path("summary").asText("").replaceAll("<[^>]+>", "").trim();
        if (rawSummary.isEmpty()) {
            rawSummary = "Television series listed in TVMaze catalog.";
        }
        String shortDesc = rawSummary.length() > 180 ? rawSummary.substring(0, 177) + "..." : rawSummary;

        String premiered = show.path("premiered").asText(null);
        String ended = show.path("ended").asText(null);
        String language = show.path("language").asText("English");
        String showType = show.path("type").asText("Scripted");
        String officialUrl = show.path("url").asText("https://www.tvmaze.com/shows/" + id);

        List<String> genres = new ArrayList<>();
        if (show.path("genres").isArray()) {
            for (JsonNode g : show.path("genres")) {
                genres.add(g.asText());
            }
        }

        String country = show.path("network").path("country").path("name").asText(
                show.path("webChannel").path("country").path("name").asText(language)
        );

        LicensedImagePayload imagePayload = null;
        String mediumImg = show.path("image").path("medium").asText("");
        String origImg = show.path("image").path("original").asText(mediumImg);
        if (!mediumImg.isEmpty()) {
            imagePayload = new LicensedImagePayload(
                    origImg,
                    mediumImg,
                    "TVMAZE",
                    "TVMaze Public Catalog",
                    "CC BY-SA TVMaze API Terms",
                    "Show artwork via TVMaze (" + name + ")",
                    null,
                    null,
                    "PERMITTED"
            );
        }

        Map<String, List<String>> props = new LinkedHashMap<>();
        props.put("instance_of", List.of("television series", showType));
        props.put("genres", genres);
        props.put("language", List.of(language));
        if (country != null && !country.isEmpty()) {
            props.put("country", List.of(country));
        }

        String resolvedCat = genres.stream().anyMatch(g -> g.equalsIgnoreCase("Anime"))
                ? "anime"
                : (categorySlugHint != null ? categorySlugHint : "movies");

        return Optional.of(new DiscoveredEntityPayload(
                getSourceCode(),
                "tvmaze:" + id,
                officialUrl,
                name,
                Collections.emptyList(),
                shortDesc,
                rawSummary,
                resolvedCat,
                "tv-web-series",
                premiered,
                ended,
                country,
                "Television Series (" + String.join(", ", genres) + ")",
                name,
                props,
                Collections.emptyList(),
                imagePayload,
                "CC BY-SA TVMaze API",
                "Data provided by TVMaze (" + officialUrl + ")"
        ));
    }
}
