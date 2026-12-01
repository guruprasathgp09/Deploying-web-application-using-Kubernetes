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
public class WikidataSourceAdapter implements KnowledgeSourceAdapter {

    private final SourceHttpGateway httpGateway;
    private final WikimediaCommonsAdapter commonsAdapter;

    private static final Map<String, String> QID_SEMANTIC_LABELS = Map.ofEntries(
            Map.entry("Q5", "human"),
            Map.entry("Q95074", "fictional character"),
            Map.entry("Q15632617", "fictional human"),
            Map.entry("Q188784", "superhero"),
            Map.entry("Q11424", "film movie"),
            Map.entry("Q5398426", "television series"),
            Map.entry("Q1107", "anime"),
            Map.entry("Q7889", "video game"),
            Map.entry("Q6581097", "male"),
            Map.entry("Q6581072", "female"),
            Map.entry("Q33999", "actor entertainer"),
            Map.entry("Q177220", "singer musician"),
            Map.entry("Q901", "scientist"),
            Map.entry("Q82955", "politician leader"),
            Map.entry("Q2066131", "athlete sportsperson"),
            Map.entry("Q12299841", "cricketer cricket"),
            Map.entry("Q937857", "footballer football"),
            Map.entry("Q668", "India"),
            Map.entry("Q17", "Japan"),
            Map.entry("Q884", "South Korea"),
            Map.entry("Q30", "United States America"),
            Map.entry("Q145", "United Kingdom Europe"),
            Map.entry("Q6256", "country"),
            Map.entry("Q515", "city"),
            Map.entry("Q8502", "mountain")
    );

    @Override
    public String getSourceCode() {
        return "WIKIDATA";
    }

    @Override
    public List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit) {
        if (query == null || query.isBlank()) {
            return Collections.emptyList();
        }
        int safeLimit = Math.clamp(limit, 1, 15);
        String encoded = URLEncoder.encode(query.trim(), StandardCharsets.UTF_8);
        String searchUrl = "https://www.wikidata.org/w/api.php?action=wbsearchentities&search=" + encoded
                + "&language=en&limit=" + safeLimit + "&format=json";

        Optional<JsonNode> searchJson = httpGateway.getJson(getSourceCode(), searchUrl);
        if (searchJson.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode searchArr = searchJson.get().path("search");
        if (!searchArr.isArray() || searchArr.isEmpty()) {
            return Collections.emptyList();
        }

        List<String> qids = new ArrayList<>();
        for (JsonNode item : searchArr) {
            String id = item.path("id").asText("");
            if (!id.isEmpty()) {
                qids.add(id);
            }
        }

        return fetchMultipleEntities(qids, categorySlugHint);
    }

    @Override
    public Optional<DiscoveredEntityPayload> fetchEntityById(String externalId) {
        if (externalId == null || externalId.isBlank()) {
            return Optional.empty();
        }
        String cleanId = externalId.replace("wikidata:", "").trim();
        List<DiscoveredEntityPayload> list = fetchMultipleEntities(List.of(cleanId), null);
        return list.stream().findFirst();
    }

    @Override
    public List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit) {
        List<String> seedQueries = getDiscoveryQueriesForCategory(categorySlug);
        int queryIdx = Math.abs(offset) % seedQueries.size();
        String chosenQuery = seedQueries.get(queryIdx);
        return searchEntities(chosenQuery, categorySlug, limit);
    }

    private List<DiscoveredEntityPayload> fetchMultipleEntities(List<String> qids, String categorySlugHint) {
        if (qids.isEmpty()) {
            return Collections.emptyList();
        }
        String joinedIds = String.join("|", qids);
        String detailsUrl = "https://www.wikidata.org/w/api.php?action=wbgetentities&ids=" + joinedIds
                + "&languages=en&props=labels|descriptions|aliases|claims&format=json";

        Optional<JsonNode> rootOpt = httpGateway.getJson(getSourceCode(), detailsUrl);
        if (rootOpt.isEmpty()) {
            return Collections.emptyList();
        }

        JsonNode entitiesNode = rootOpt.get().path("entities");
        List<DiscoveredEntityPayload> results = new ArrayList<>();

        for (String qid : qids) {
            JsonNode entityNode = entitiesNode.path(qid);
            if (entityNode.isMissingNode()) continue;

            String label = entityNode.path("labels").path("en").path("value").asText("");
            String description = entityNode.path("descriptions").path("en").path("value").asText("");
            if (label.isEmpty() || description.isEmpty() || label.startsWith("Q")) {
                continue;
            }

            List<String> aliases = new ArrayList<>();
            JsonNode aliasArr = entityNode.path("aliases").path("en");
            if (aliasArr.isArray()) {
                for (JsonNode a : aliasArr) {
                    String val = a.path("value").asText("");
                    if (!val.isEmpty()) aliases.add(val);
                }
            }

            JsonNode claims = entityNode.path("claims");
            Map<String, List<String>> extractedProps = new LinkedHashMap<>();
            List<RelatedEntityRef> relationships = new ArrayList<>();

            // P31: instance of
            List<String> instanceOf = extractEntityClaimValues(claims, "P31", relationships, "INSTANCE_OF");
            extractedProps.put("instance_of", instanceOf);

            // P21: sex or gender
            List<String> gender = extractEntityClaimValues(claims, "P21", null, null);
            extractedProps.put("gender", gender);

            // P106: occupation
            List<String> occupations = extractEntityClaimValues(claims, "P106", relationships, "OCCUPATION");
            extractedProps.put("occupation", occupations);

            // P27: country of citizenship / P495: country of origin / P17: country
            List<String> countries = new ArrayList<>();
            countries.addAll(extractEntityClaimValues(claims, "P27", relationships, "CITIZEN_OF"));
            countries.addAll(extractEntityClaimValues(claims, "P495", relationships, "COUNTRY_OF_ORIGIN"));
            countries.addAll(extractEntityClaimValues(claims, "P17", null, null));
            extractedProps.put("country", countries);

            // P1080 / P1441: present in work / fictional universe
            List<String> universes = extractEntityClaimValues(claims, "P1080", relationships, "FROM_UNIVERSE");
            universes.addAll(extractEntityClaimValues(claims, "P1441", relationships, "APPEARS_IN"));
            extractedProps.put("universe", universes);

            // P569: birth date / P571: inception
            String birthOrInception = extractTimeClaim(claims, "P569");
            if (birthOrInception == null) {
                birthOrInception = extractTimeClaim(claims, "P571");
            }
            if (birthOrInception == null) {
                birthOrInception = extractTimeClaim(claims, "P577"); // publication date
            }

            // P570: death date
            String deathDate = extractTimeClaim(claims, "P570");

            // P18: image from Wikimedia Commons
            String commonsFile = extractStringClaim(claims, "P18");
            LicensedImagePayload licensedImage = null;
            if (commonsFile != null) {
                licensedImage = commonsAdapter.resolveLicensedCommonsImage(commonsFile, label).orElse(null);
            }

            String nationality = countries.isEmpty() ? null : String.join(", ", countries);
            String occupationStr = occupations.isEmpty() ? description : String.join(", ", occupations);

            results.add(new DiscoveredEntityPayload(
                    getSourceCode(),
                    qid,
                    "https://www.wikidata.org/wiki/" + qid,
                    label,
                    aliases,
                    description,
                    description + " (Verified via Wikidata Knowledge Graph " + qid + ")",
                    categorySlugHint,
                    null,
                    birthOrInception,
                    deathDate,
                    nationality,
                    occupationStr,
                    universes.isEmpty() ? null : universes.get(0),
                    extractedProps,
                    relationships,
                    licensedImage,
                    "CC0 1.0 Universal Public Domain Dedication",
                    "Wikidata contributors (" + qid + " - " + label + ")"
            ));
        }

        return results;
    }

    private List<String> extractEntityClaimValues(
            JsonNode claims,
            String propertyId,
            List<RelatedEntityRef> relationshipsOut,
            String relationType) {
        JsonNode propArr = claims.path(propertyId);
        if (!propArr.isArray()) return Collections.emptyList();

        List<String> values = new ArrayList<>();
        for (JsonNode statement : propArr) {
            String targetQid = statement.path("mainsnak").path("datavalue").path("value").path("id").asText("");
            if (!targetQid.isEmpty()) {
                String readable = QID_SEMANTIC_LABELS.getOrDefault(targetQid, targetQid);
                values.add(readable);
                if (relationshipsOut != null && relationType != null && relationshipsOut.size() < 8) {
                    relationshipsOut.add(new RelatedEntityRef(targetQid, readable, relationType));
                }
            }
        }
        return values;
    }

    private String extractTimeClaim(JsonNode claims, String propertyId) {
        JsonNode propArr = claims.path(propertyId);
        if (propArr.isArray() && !propArr.isEmpty()) {
            String time = propArr.get(0).path("mainsnak").path("datavalue").path("value").path("time").asText("");
            if (!time.isEmpty()) {
                return time.replace("+", "").substring(0, Math.min(10, time.length() - 1));
            }
        }
        return null;
    }

    private String extractStringClaim(JsonNode claims, String propertyId) {
        JsonNode propArr = claims.path(propertyId);
        if (propArr.isArray() && !propArr.isEmpty()) {
            String val = propArr.get(0).path("mainsnak").path("datavalue").path("value").asText("");
            if (!val.isEmpty()) return val;
        }
        return null;
    }

    private List<String> getDiscoveryQueriesForCategory(String categorySlug) {
        if (categorySlug == null) {
            return List.of("Rajinikanth", "Kamal Haasan", "Mohanlal", "Mammootty", "Shah Rukh Khan", "Virat Kohli", "Sachin Tendulkar", "Taj Mahal");
        }
        return switch (categorySlug.toLowerCase()) {
            case "movies" -> List.of("Rajinikanth", "Kamal Haasan", "Mohanlal", "Mammootty", "Allu Arjun", "Prabhas", "Shah Rukh Khan", "Bong Joon-ho", "Hayao Miyazaki", "Christopher Nolan");
            case "superheroes" -> List.of("Daredevil", "Green Lantern", "Nightwing", "Storm Marvel", "Silver Surfer", "Supergirl", "Shazam");
            case "anime" -> List.of("Ichigo Kurosaki", "Kakashi Hatake", "Itachi Uchiha", "Killua Zoldyck", "Gon Freecss", "Nezuko Kamado", "Spike Spiegel");
            case "fictional-characters" -> List.of("Geralt of Rivia", "Arthur Morgan", "Cloud Strife", "Princess Zelda", "Hannibal Lecter", "Percy Jackson", "Aragorn");
            case "celebrities" -> List.of("A. R. Rahman", "Ilaiyaraaja", "Vijay Tamil actor", "MrBeast", "PewDiePie", "Zendaya", "Rihanna");
            case "historical-figures" -> List.of("C. V. Raman", "Srinivasa Ramanujan", "APJ Abdul Kalam", "Chhatrapati Shivaji", "Raja Raja Chola I", "Ashoka", "Ada Lovelace", "Galileo Galilei");
            case "animals" -> List.of("Bengal Tiger", "King Cobra", "Indian Peafowl", "Snow Leopard", "Blue Whale", "Komodo Dragon", "Platypus");
            case "vehicles" -> List.of("Concorde", "Royal Enfield Bullet", "Porsche 911", "Airbus A380", "Saturn V", "Suzuki Hayabusa");
            case "objects" -> List.of("Rubik's Cube", "Telescope", "Stethoscope", "Violin", "Tabla", "Sitar");
            case "sports" -> List.of("Sachin Tendulkar", "Virat Kohli", "MS Dhoni", "Neeraj Chopra", "Viswanathan Anand", "P. V. Sindhu", "Max Verstappen", "Novak Djokovic");
            case "geography-history" -> List.of("Taj Mahal", "Mount Everest", "Brihadisvara Temple", "Eiffel Tower", "Great Wall of China", "River Ganges", "Machu Picchu");
            case "culture-knowledge" -> List.of("Biryani", "Masala Dosa", "Mahabharata", "Ramayana", "Thirukkural", "Bharatanatyam", "Chess");
            default -> List.of("Rajinikanth", "Virat Kohli", "Taj Mahal", "Bengal Tiger", "Srinivasa Ramanujan");
        };
    }
}
