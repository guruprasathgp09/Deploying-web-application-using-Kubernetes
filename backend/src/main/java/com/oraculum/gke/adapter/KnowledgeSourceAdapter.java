package com.oraculum.gke.adapter;

import java.util.List;
import java.util.Optional;

public interface KnowledgeSourceAdapter {

    String getSourceCode();

    List<DiscoveredEntityPayload> searchEntities(String query, String categorySlugHint, int limit);

    Optional<DiscoveredEntityPayload> fetchEntityById(String externalId);

    List<DiscoveredEntityPayload> discoverByCategory(String categorySlug, int offset, int limit);
}
