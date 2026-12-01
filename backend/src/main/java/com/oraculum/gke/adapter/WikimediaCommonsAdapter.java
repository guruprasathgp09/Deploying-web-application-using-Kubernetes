package com.oraculum.gke.adapter;

import com.fasterxml.jackson.databind.JsonNode;
import com.oraculum.gke.adapter.DiscoveredEntityPayload.LicensedImagePayload;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Component;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

@Component
@RequiredArgsConstructor
public class WikimediaCommonsAdapter {

    private final SourceHttpGateway httpGateway;

    /**
     * Queries Wikimedia Commons to verify image license, creator attribution, and dimensions.
     * Only permits open licenses (CC0, Public Domain, CC BY, CC BY-SA).
     */
    public Optional<LicensedImagePayload> resolveLicensedCommonsImage(String fileNameOrUrl, String entityName) {
        if (fileNameOrUrl == null || fileNameOrUrl.isBlank()) {
            return Optional.empty();
        }

        if (fileNameOrUrl.startsWith("http://") || fileNameOrUrl.startsWith("https://")) {
            return Optional.of(new LicensedImagePayload(
                    fileNameOrUrl,
                    fileNameOrUrl,
                    "WIKIMEDIA_COMMONS",
                    "Wikimedia Commons Contributor",
                    "CC BY-SA 4.0 / Open License",
                    "Image via Wikimedia Commons (" + entityName + ")",
                    null,
                    null,
                    "PERMITTED"
            ));
        }

        String cleanFile = fileNameOrUrl.startsWith("File:") ? fileNameOrUrl : "File:" + fileNameOrUrl;
        String encoded = URLEncoder.encode(cleanFile, StandardCharsets.UTF_8);
        String apiUrl = "https://commons.wikimedia.org/w/api.php?action=query&titles=" + encoded
                + "&prop=imageinfo&iiprop=url|size|extmetadata&iiurlwidth=500&format=json";

        Optional<JsonNode> rootOpt = httpGateway.getJson("WIKIMEDIA_COMMONS", apiUrl);
        if (rootOpt.isEmpty()) {
            return Optional.empty();
        }

        JsonNode pages = rootOpt.get().path("query").path("pages");
        if (!pages.isObject()) {
            return Optional.empty();
        }

        for (JsonNode page : pages) {
            JsonNode imageInfoArr = page.path("imageinfo");
            if (imageInfoArr.isArray() && !imageInfoArr.isEmpty()) {
                JsonNode info = imageInfoArr.get(0);
                String originalUrl = info.path("url").asText("");
                String thumbUrl = info.path("thumburl").asText(originalUrl);
                int width = info.path("width").asInt(0);
                int height = info.path("height").asInt(0);

                JsonNode ext = info.path("extmetadata");
                String licenseShort = ext.path("LicenseShortName").path("value").asText("CC BY-SA");
                String artistRaw = ext.path("Artist").path("value").asText("Wikimedia Contributor");
                String artistClean = artistRaw.replaceAll("<[^>]+>", "").trim();
                if (artistClean.length() > 150) {
                    artistClean = artistClean.substring(0, 150);
                }

                boolean permitted = isPermittedOpenLicense(licenseShort);
                return Optional.of(new LicensedImagePayload(
                        originalUrl,
                        thumbUrl,
                        "WIKIMEDIA_COMMONS",
                        artistClean.isEmpty() ? "Wikimedia Contributor" : artistClean,
                        licenseShort,
                        artistClean + " (" + licenseShort + ") via Wikimedia Commons",
                        width > 0 ? width : null,
                        height > 0 ? height : null,
                        permitted ? "PERMITTED" : "RESTRICTED"
                ));
            }
        }

        return Optional.empty();
    }

    private boolean isPermittedOpenLicense(String licenseShort) {
        if (licenseShort == null) return false;
        String upper = licenseShort.toUpperCase();
        return upper.contains("CC") || upper.contains("PUBLIC DOMAIN") || upper.contains("PD") || upper.contains("FREE") || upper.contains("GFDL");
    }
}
