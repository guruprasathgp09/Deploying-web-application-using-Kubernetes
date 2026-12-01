package com.oraculum.gke.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.*;

@Component
@RequiredArgsConstructor
public class GbifSourceAdapter implements KnowledgeSourceAdapter {

    private final SourceHttpGateway httpGateway;

    @Override
    public String getSourceCode() {
        return "GBIF";
    }

    @Override
    public List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        int safeLimit = Math.clamp(limit, 1, 10);
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String url = "https://api.gbif.org/v1/species/search?q=" + encoded + "&rank=SPECIES&status=ACCEPTED&limit=" + safeLimit;

        Optional<JsonNode> rootOpt = httpGateway.getJson(getSourceCode(), url);
        if (rootOpt.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode resultsArr = rootOpt.get().path("results");
        if (!resultsArr.isArray()) {
            return Collections.emptyList();
        }

        List<DiscoveredEntityPayload> list = new ArrayList<>();
        for (JsonNode sp : resultsArr) {
            parseSpeciesNode(sp).ifPresent(list::add);
        }
        return list;
    }

    @Override
    public Optional<DiscoveredEntityPayload> fetchEntityById(String externalId) {
        String cleanKey = externalId.replace("gbif:", "").trim();
        String url = "https://api.gbif.org/v1/species/" + cleanKey;
        Optional<JsonNode> spOpt = httpGateway.getJson(getSourceCode(), url);
        return spOpt.flatMap(this::parseSpeciesNode);
    }

    @Override
    public List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit) {
        List<String> queries = List.of("Panthera tigris", "Elephas maximus", "Balaenoptera musculus", "Aquila chrysaetos", "Ophiophagus hannah", "Ailuropoda melanoleuca");
        String q = queries.get(Math.abs(offset) % queries.size());
        return searchEntities(q, "animals", limit);
    }

    private Optional<DiscoveredEntityPayload> parseSpeciesNode(JsonNode sp) {
        long key = sp.path("key").asLong(0);
        String canonicalName = sp.path("canonicalName").asText(sp.path("scientificName").asText(""));
        if (key == 0 || canonicalName.isEmpty()) {
            return Optional.empty();
        }

        List<String> aliases = new ArrayList<>();
        String primaryDisplay = canonicalName;
        JsonNode vernaculars = sp.path("vernacularNames");
        if (vernaculars.isArray()) {
            for (JsonNode v : vernaculars) {
                String lang = v.path("language").asText("eng");
                String vName = v.path("vernacularName").asText("");
                if (!vName.isEmpty()) {
                    aliases.add(vName);
                    if (("eng".equalsIgnoreCase(lang) || "en".equalsIgnoreCase(lang)) && primaryDisplay.equals(canonicalName)) {
                        primaryDisplay = vName + " (" + canonicalName + ")";
                    }
                }
            }
        }

        String kingdom = sp.path("kingdom").asText("Animalia");
        String phylum = sp.path("phylum").asText("");
        String taxClass = sp.path("class").asText("");
        String order = sp.path("order").asText("");
        String family = sp.path("family").asText("");

        List<String> habitats = new ArrayList<>();
        if (sp.path("habitats").isArray()) {
            for (JsonNode h : sp.path("habitats")) {
                habitats.add(h.asText());
            }
        }

        String shortDesc = String.format("Biological species (%s) in class %s, order %s, family %s.",
                canonicalName,
                taxClass.isEmpty() ? kingdom : taxClass,
                order.isEmpty() ? "N/A" : order,
                family.isEmpty() ? "N/A" : family);

        Map<String, List<String>> props = new LinkedHashMap<>();
        props.put("instance_of", List.of("species", "animal", kingdom));
        if (!taxClass.isEmpty()) props.put("class", List.of(taxClass));
        if (!order.isEmpty()) props.put("order", List.of(order));
        if (!family.isEmpty()) props.put("family", List.of(family));
        if (!habitats.isEmpty()) props.put("habitats", habitats);

        String subcat = "mammals-wildlife";
        if ("Aves".equalsIgnoreCase(taxClass)) subcat = "birds-avian";
        else if ("Plantae".equalsIgnoreCase(kingdom)) subcat = "plants-trees-flowers";
        else if (habitats.contains("MARINE") || "Actinopterygii".equalsIgnoreCase(taxClass)) subcat = "marine-life";

        return Optional.of(new DiscoveredEntityPayload(
                getSourceCode(),
                "gbif:" + key,
                "https://www.gbif.org/species/" + key,
                primaryDisplay,
                aliases,
                shortDesc,
                shortDesc + " Indexed from the Global Biodiversity Information Facility (GBIF).",
                "animals",
                subcat,
                null,
                null,
                null,
                taxClass.isEmpty() ? kingdom : taxClass,
                null,
                props,
                Collections.emptyList(),
                null,
                "CC0 / CC BY 4.0 GBIF Open Biodiversity Data",
                "GBIF Backbone Taxonomy (gbif:" + key + " - " + canonicalName + ")"
        ));
    }
}
