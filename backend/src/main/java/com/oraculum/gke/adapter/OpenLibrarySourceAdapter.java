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
public class OpenLibrarySourceAdapter implements KnowledgeSourceAdapter {

    private final SourceHttpGateway httpGateway;

    @Override
    public String getSourceCode() {
        return "OPEN_LIBRARY";
    }

    @Override
    public List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        int safeLimit = Math.clamp(limit, 1, 10);
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = "https://openlibrary.org/search.json?q=" + encoded + "&limit=" + safeLimit;

        Optional<JsonNode> rootOpt = httpGateway.getJson(getSourceCode(), url);
        if (rootOpt.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode docs = rootOpt.get().path("docs");
        if (!docs.isArray()) {
            return Collections.emptyList();
        }

        List<DiscoveredEntityPayload> results = new ArrayList<>();
        for (JsonNode doc : docs) {
            parseBookDoc(doc).ifPresent(results::add);
        }
        return results;
    }

    @Override
    public Optional<DiscoveredEntityPayload> fetchEntityById(String externalId) {
        return searchEntities(externalId, "culture-knowledge", 1).stream().findFirst();
    }

    @Override
    public List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit) {
        List<String> queries = List.of("The Hobbit", "wings of fire kalam", "Sherlock Holmes", "Dune Frank Herbert", "Geetanjali Tagore", "Harry Potter");
        String q = queries.get(Math.abs(offset) % queries.size());
        return searchEntities(q, "culture-knowledge", limit);
    }

    private Optional<DiscoveredEntityPayload> parseBookDoc(JsonNode doc) {
        String key = doc.path("key").asText("");
        String title = doc.path("title").asText("");
        if (key.isEmpty() || title.isEmpty()) {
            return Optional.empty();
        }

        List<String> authors = new ArrayList<>();
        if (doc.path("author_name").isArray()) {
            for (JsonNode a : doc.path("author_name")) {
                authors.add(a.asText());
            }
        }
        String authorStr = authors.isEmpty() ? "Unknown Author" : String.join(", ", authors);
        int firstYear = doc.path("first_publish_year").asInt(0);

        List<String> subjects = new ArrayList<>();
        if (doc.path("subject").isArray()) {
            for (int i = 0; i < Math.min(8, doc.path("subject").size()); i++) {
                subjects.add(doc.path("subject").get(i).asText());
            }
        }

        long coverId = doc.path("cover_i").asLong(0);
        LicensedImagePayload imagePayload = null;
        if (coverId > 0) {
            String coverUrl = "https://covers.openlibrary.org/b/id/" + coverId + "-L.jpg";
            String thumbUrl = "https://covers.openlibrary.org/b/id/" + coverId + "-M.jpg";
            imagePayload = new LicensedImagePayload(
                    coverUrl,
                    thumbUrl,
                    "OPEN_LIBRARY",
                    authorStr,
                    "Open Library Catalog Cover Terms",
                    "Cover art via Open Library (" + title + ")",
                    null,
                    null,
                    "PERMITTED"
            );
        }

        String shortDesc = "Literary work by " + authorStr + (firstYear > 0 ? " (First published " + firstYear + ")." : ".");

        Map<String, List<String>> props = new LinkedHashMap<>();
        props.put("instance_of", List.of("book", "literary work"));
        props.put("authors", authors);
        if (!subjects.isEmpty()) props.put("subjects", subjects);

        List<RelatedEntityRef> related = new ArrayList<>();
        for (String a : authors) {
            related.add(new RelatedEntityRef("author:" + a, a, "AUTHORED_BY"));
        }

        return Optional.of(new DiscoveredEntityPayload(
                getSourceCode(),
                "openlib:" + key.replace("/works/", ""),
                "https://openlibrary.org" + key,
                title,
                Collections.emptyList(),
                shortDesc,
                shortDesc + " Subjects: " + String.join(", ", subjects),
                "culture-knowledge",
                "books-music-cuisine",
                firstYear > 0 ? String.valueOf(firstYear) : null,
                null,
                null,
                "Book / Literary Work",
                null,
                props,
                related,
                imagePayload,
                "CC0 1.0 Public Domain Catalog Metadata",
                "Open Library (" + key + " - " + title + ")"
        ));
    }
}
