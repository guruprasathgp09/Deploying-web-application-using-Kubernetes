package com.oraculum.gke.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.LicensedImagePayload;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.RelatedEntityRef;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@RequiredArgsConstructor
public class WikipediaSourceAdapter implements KnowledgeSourceAdapter {

    private final SourceHttpGateway httpGateway;

    @Override
    public String getSourceCode() {
        return "WIKIPEDIA";
    }

    @Override
    public List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        int safeLimit = Math.clamp(limit, 1, 12);
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String searchUrl = "https://en.wikipedia.org/w/api.php?action=query&list=search&srsearch=" + encoded
                + "&srlimit=" + safeLimit + "&format=json";

        Optional<JsonNode> searchJson = httpGateway.getJson(getSourceCode(), searchUrl);
        if (searchJson.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode items = searchJson.get().path("query").path("search");
        if (!items.isArray() || items.isEmpty()) {
            return Collections.emptyList();
        }

        List<DiscoveredEntityPayload> results = new ArrayList<>();
        for (JsonNode item : items) {
            String title = item.path("title").asText("");
            if (!title.isEmpty()) {
                fetchEntityById(title).ifPresent(p -> {
                    results.add(withCategoryHint(p, categorySlugHint));
                });
            }
        }
        return results;
    }

    @Override
    public Optional<DiscoveredEntityPayload> fetchEntityById(String externalId) {
        if (externalId == null || externalId.isBlank()) {
            return Optional.empty();
        }
        String cleanTitle = externalId.replace("enwiki:", "").trim().replace(" ", "_");
        String encodedTitle = URLEncoder.encode(cleanTitle, StandardCharsets.UTF_8);
        String summaryUrl = "https://en.wikipedia.org/api/rest_v1/page/summary/" + encodedTitle;

        Optional<JsonNode> summaryOpt = httpGateway.getJson(getSourceCode(), summaryUrl);
        if (summaryOpt.isEmpty()) {
            return Optional.empty();
        }

        JsonNode node = summaryOpt.get();
        String type = node.path("type").asText("");
        if ("disambiguation".equalsIgnoreCase(type)) {
            return Optional.empty();
        }

        String title = node.path("title").asText("");
        String shortDesc = node.path("description").asText("");
        String extract = node.path("extract").asText("");
        String wikibaseItem = node.path("wikibase_item").asText("");
        String pageUrl = node.path("content_urls").path("desktop").path("page")
                .asText("https://en.wikipedia.org/wiki/" + cleanTitle);

        if (title.isEmpty() || extract.isEmpty()) {
            return Optional.empty();
        }
        if (shortDesc.isEmpty()) {
            shortDesc = extract.length() > 160 ? extract.substring(0, 157) + "..." : extract;
        }

        LicensedImagePayload imagePayload = null;
        JsonNode thumbNode = node.path("thumbnail");
        if (thumbNode.isObject() && !thumbNode.path("source").asText("").isEmpty()) {
            String thumbUrl = thumbNode.path("source").asText();
            String origUrl = node.path("originalimage").path("source").asText(thumbUrl);
            int width = thumbNode.path("width").asInt(400);
            int height = thumbNode.path("height").asInt(400);
            imagePayload = new LicensedImagePayload(
                    origUrl,
                    thumbUrl,
                    "WIKIMEDIA_COMMONS",
                    "Wikipedia / Wikimedia Commons",
                    "CC BY-SA 4.0",
                    "Wikimedia Commons image for " + title,
                    width,
                    height,
                    "PERMITTED"
            );
        }

        Map<String, List<String>> props = new LinkedHashMap<>();
        props.put("summary_description", List.of(shortDesc));
        props.put("extract_text", List.of(extract));
        if (!wikibaseItem.isEmpty()) {
            props.put("wikidata_qid", List.of(wikibaseItem));
        }

        List<RelatedEntityRef> related = new ArrayList<>();
        if (!wikibaseItem.isEmpty()) {
            related.add(new RelatedEntityRef(wikibaseItem, title, "WIKIDATA_EQUIVALENT"));
        }

        return Optional.of(new DiscoveredEntityPayload(
                getSourceCode(),
                "enwiki:" + title.replace(" ", "_"),
                pageUrl,
                title,
                Collections.emptyList(),
                shortDesc,
                extract,
                null,
                null,
                null,
                null,
                null,
                shortDesc,
                null,
                props,
                related,
                imagePayload,
                "CC BY-SA 4.0 Attribution-ShareAlike",
                "Wikipedia contributors - " + title + " (" + pageUrl + ")"
        ));
    }

    @Override
    public List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit) {
        String query = switch (categorySlug != null ? categorySlug.toLowerCase() : "") {
            case "movies" -> "Indian cinema film actors directors";
            case "sports" -> "World Cup cricket football champions";
            case "geography-history" -> "UNESCO World Heritage Sites monuments";
            case "culture-knowledge" -> "Indian cuisine classical music literature";
            case "animals" -> "Apex predators endangered mammals";
            default -> "Notable historical and cultural icons";
        };
        return searchEntities(query, categorySlug, limit);
    }

    private DiscoveredEntityPayload withCategoryHint(DiscoveredEntityPayload p, String categorySlugHint) {
        return new DiscoveredEntityPayload(
                p.sourceCode(), p.externalId(), p.sourceUrl(), p.primaryName(), p.aliases(),
                p.shortDescription(), p.detailedDescription(), categorySlugHint, p.subcategorySlugHint(),
                p.inceptionOrBirthDate(), p.dissolutionOrDeathDate(), p.nationalityOrOrigin(),
                p.occupationOrType(), p.associatedFranchise(), p.properties(), p.relationships(),
                p.licensedImage(), p.licenseInfo(), p.attributionText()
        );
    }
}
