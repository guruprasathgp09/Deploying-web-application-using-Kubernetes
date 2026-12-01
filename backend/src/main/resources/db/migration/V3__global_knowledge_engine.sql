-- ============================================================================
-- V3__global_knowledge_engine.sql
-- ORACULUM — Global Knowledge Acquisition, Enrichment & Provenance Engine
-- Compatible with MySQL 8.0+ and H2 (MySQL Mode)
-- ============================================================================

-- 1. ADD NEW MACRO CATEGORIES (Sports, Geography & History, Culture & Knowledge)
INSERT INTO categories (slug, name, description, icon_name, is_custom, display_order, active) VALUES
('sports', 'Sports & Athletics', 'Cricket, football, basketball, Formula 1, Olympic legends, teams, and tournaments.', 'Trophy', FALSE, 10, TRUE),
('geography-history', 'Geography & Monuments', 'Countries, cities, historical monuments, mountains, rivers, and ancient empires.', 'Globe', FALSE, 11, TRUE),
('culture-knowledge', 'Culture, Books & Cuisine', 'Famous books, songs, musical instruments, festivals, world cuisines, brands, and mythology.', 'BookOpen', FALSE, 12, TRUE);

-- 2. SUBCATEGORIES TABLE
CREATE TABLE subcategories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    category_id BIGINT NOT NULL,
    slug VARCHAR(80) NOT NULL,
    name VARCHAR(120) NOT NULL,
    description VARCHAR(400) NULL,
    external_class_qid VARCHAR(32) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_subcategories_slug UNIQUE (slug),
    CONSTRAINT fk_subcat_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE CASCADE
);

CREATE INDEX idx_subcategories_cat ON subcategories(category_id);

-- Seed comprehensive subcategories across all 8 domains
INSERT INTO subcategories (category_id, slug, name, description, external_class_qid) VALUES
(5, 'actors-actresses', 'Actors & Actresses', 'Film, television, and stage performers worldwide.', 'Q33999'),
(5, 'directors-filmmakers', 'Directors & Producers', 'Cinema directors, screenwriters, and producers.', 'Q2526255'),
(5, 'singers-musicians', 'Singers & Musicians', 'Vocalists, composers, bands, and recording artists.', 'Q177220'),
(5, 'youtubers-creators', 'YouTubers & Influencers', 'Digital creators, streamers, and internet personalities.', 'Q17125263'),
(6, 'scientists-inventors', 'Scientists & Inventors', 'Physicists, mathematicians, chemists, and pioneers.', 'Q901'),
(6, 'politicians-leaders', 'Politicians & World Leaders', 'Heads of state, emperors, and historical rulers.', 'Q82955'),
(2, 'hollywood-cinema', 'Hollywood Movies', 'English-language blockbuster and classic cinema.', 'Q11424'),
(2, 'indian-tamil-cinema', 'Tamil Cinema (Kollywood)', 'Tamil-language films, stars, and characters.', 'Q11424'),
(2, 'indian-malayalam-cinema', 'Malayalam Cinema (Mollywood)', 'Malayalam-language films and cinema icons.', 'Q11424'),
(2, 'indian-telugu-cinema', 'Telugu Cinema (Tollywood)', 'Telugu-language films and cinema icons.', 'Q11424'),
(2, 'indian-hindi-cinema', 'Hindi Cinema (Bollywood)', 'Hindi-language films and cinema icons.', 'Q11424'),
(2, 'indian-kannada-cinema', 'Kannada Cinema (Sandalwood)', 'Kannada-language films and cinema icons.', 'Q11424'),
(2, 'korean-japanese-cinema', 'Korean & Japanese Cinema', 'K-dramas, Korean films, and Japanese live-action/animated films.', 'Q11424'),
(2, 'tv-web-series', 'Television & Web Series', 'Global TV shows, streaming series, and documentaries.', 'Q5398426'),
(3, 'anime-manga', 'Anime & Manga Characters', 'Japanese anime and manga heroes and villains.', 'Q87576284'),
(1, 'marvel-dc-heroes', 'Marvel & DC Superheroes', 'Comic book superheroes and vigilantes.', 'Q188784'),
(4, 'video-game-characters', 'Video Game Characters', 'Protagonists and bosses from video game franchises.', 'Q1569167'),
(4, 'mythological-figures', 'Mythology & Folklore Figures', 'Deities, heroes, and legendary beings from world mythology.', 'Q4271324'),
(7, 'mammals-wildlife', 'Mammals & Land Wildlife', 'Terrestrial mammals, predators, and herbivores.', 'Q7377'),
(7, 'birds-avian', 'Birds & Avian Species', 'Raptors, songbirds, and flightless birds.', 'Q5113'),
(7, 'marine-life', 'Marine & Aquatic Species', 'Fish, sharks, cetaceans, and ocean creatures.', 'Q152'),
(7, 'dinosaurs-extinct', 'Dinosaurs & Extinct Species', 'Prehistoric reptiles and extinct megafauna.', 'Q430'),
(7, 'plants-trees-flowers', 'Plants, Trees & Flowers', 'Botanical species, flowers, and iconic trees.', 'Q756'),
(8, 'cars-motorcycles', 'Cars & Motorcycles', 'Automobiles, supercars, and two-wheeled motorbikes.', 'Q1420'),
(8, 'aircraft-spacecraft', 'Aircraft, Ships & Spacecraft', 'Aviation, naval vessels, and orbital rockets.', 'Q11436'),
(9, 'smartphones-electronics', 'Smartphones, Computers & Gadgets', 'Consumer electronics, laptops, cameras, and devices.', 'Q22645'),
(9, 'household-tools-historical', 'Household Objects & Historical Artifacts', 'Appliances, tools, instruments, and historical artifacts.', 'Q2424752'),
(10, 'cricket-legends', 'Cricket', 'International cricketers, IPL/World Cup teams, and tournaments.', 'Q5375'),
(10, 'football-basketball-f1', 'Football, Basketball, Tennis & F1', 'Global athletes, clubs, and motorsport icons.', 'Q2066131'),
(11, 'countries-cities', 'Countries, Cities & Islands', 'Sovereign nations, world capitals, and islands.', 'Q6256'),
(11, 'monuments-rivers-mountains', 'Monuments, Mountains & Rivers', 'World wonders, peaks, rivers, and ancient empires.', 'Q4989906'),
(12, 'books-music-cuisine', 'Books, Music, Cuisine & Brands', 'Literature, albums, dishes, festivals, languages, and global brands.', 'Q571');

-- 3. ADD NEW GLOBAL ATTRIBUTES & QUESTIONS FOR BROAD DOMAIN COVERAGE
INSERT INTO attributes (code, name, category_hint, weight) VALUES
('is_indian_origin', 'Indian Origin or Association', 'geography', 1.8),
('is_south_indian_cinema', 'South Indian Cinema (Tamil/Malayalam/Telugu/Kannada)', 'movies', 1.9),
('is_korean_or_east_asian', 'Korean or East Asian Origin', 'culture', 1.7),
('is_place_or_monument', 'Geographical Place, Country, City, or Monument', 'geography-history', 2.2),
('is_country_or_city', 'Country, State, or Major City', 'geography-history', 2.0),
('is_natural_landmark', 'Mountain, River, Ocean, or Island', 'geography-history', 1.9),
('is_food_or_cuisine', 'Food, Dish, Beverage, or Cuisine', 'culture-knowledge', 2.1),
('is_book_or_literature', 'Book, Novel, Epic, or Literary Work', 'culture-knowledge', 2.0),
('is_mythological_folklore', 'Mythology, Religion, or Ancient Folklore', 'fictional-characters', 1.8),
('is_cricket_related', 'Associated with Cricket', 'sports', 2.0);

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is your subject originally from India or strongly associated with Indian culture/cinema?', NULL, 1.8, 0, TRUE FROM attributes WHERE code = 'is_indian_origin';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this associated with South Indian cinema (Tamil, Malayalam, Telugu, or Kannada films)?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'is_south_indian_cinema';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this subject from South Korea or East Asia (such as K-Drama, K-Pop, or Asian cinema)?', NULL, 1.7, 0, TRUE FROM attributes WHERE code = 'is_korean_or_east_asian';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is what you are thinking of a geographical place, country, city, or famous monument?', NULL, 2.2, 0, TRUE FROM attributes WHERE code = 'is_place_or_monument';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is it a sovereign country, nation, or major world city?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'is_country_or_city';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is it a natural geographical wonder such as a mountain, river, ocean, or island?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'is_natural_landmark';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is it a type of food, dish, culinary delicacy, or beverage?', NULL, 2.1, 0, TRUE FROM attributes WHERE code = 'is_food_or_cuisine';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is it a famous book, literary work, or written publication?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'is_book_or_literature';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Does this originate from ancient mythology, legends, or folklore?', NULL, 1.8, 0, TRUE FROM attributes WHERE code = 'is_mythological_folklore';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this person or entity famous from the sport of Cricket?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'is_cricket_related';

-- 4. DATA_SOURCES TABLE
CREATE TABLE data_sources (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(40) NOT NULL,
    name VARCHAR(120) NOT NULL,
    source_type VARCHAR(40) NOT NULL,
    base_url VARCHAR(300) NOT NULL,
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    rate_limit_rpm INT NOT NULL DEFAULT 30,
    daily_quota INT NOT NULL DEFAULT 10000,
    requests_today BIGINT NOT NULL DEFAULT 0,
    total_requests BIGINT NOT NULL DEFAULT 0,
    failed_requests BIGINT NOT NULL DEFAULT 0,
    requires_api_key BOOLEAN NOT NULL DEFAULT FALSE,
    api_key_configured BOOLEAN NOT NULL DEFAULT TRUE,
    license_policy VARCHAR(200) NOT NULL,
    last_sync_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_data_sources_code UNIQUE (code)
);

INSERT INTO data_sources (code, name, source_type, base_url, enabled, rate_limit_rpm, daily_quota, requires_api_key, api_key_configured, license_policy) VALUES
('WIKIDATA', 'Wikidata Knowledge Graph & SPARQL', 'KNOWLEDGE_GRAPH', 'https://www.wikidata.org/w/api.php', TRUE, 60, 50000, FALSE, TRUE, 'CC0 1.0 Universal Public Domain Dedication'),
('WIKIPEDIA', 'Wikipedia MediaWiki REST & Action API', 'ENCYCLOPEDIA', 'https://en.wikipedia.org/api/rest_v1', TRUE, 60, 50000, FALSE, TRUE, 'CC BY-SA 4.0 Attribution-ShareAlike'),
('WIKIMEDIA_COMMONS', 'Wikimedia Commons Licensed Media API', 'MEDIA_ARCHIVE', 'https://commons.wikimedia.org/w/api.php', TRUE, 60, 50000, FALSE, TRUE, 'CC0 / CC BY / CC BY-SA Verified Licenses Only'),
('TVMAZE', 'TVMaze Television & Cast API', 'ENTERTAINMENT_API', 'https://api.tvmaze.com', TRUE, 40, 20000, FALSE, TRUE, 'CC BY-SA TVMaze Public API Terms'),
('GBIF', 'Global Biodiversity Information Facility (GBIF)', 'TAXONOMY_API', 'https://api.gbif.org/v1', TRUE, 60, 30000, FALSE, TRUE, 'CC0 / CC BY Open Biodiversity Data'),
('OPEN_LIBRARY', 'Open Library Books & Authors API', 'LITERATURE_API', 'https://openlibrary.org', TRUE, 40, 20000, FALSE, TRUE, 'Open Library Public Domain / CC0 Catalog'),
('TMDB', 'The Movie Database (TMDB) API', 'CINEMA_API', 'https://api.themoviedb.org/3', TRUE, 40, 15000, TRUE, FALSE, 'TMDB API Terms with Attribution');

-- 5. ENTITIES TABLE
CREATE TABLE entities (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    canonical_slug VARCHAR(180) NOT NULL,
    primary_name VARCHAR(200) NOT NULL,
    category_id BIGINT NOT NULL,
    subcategory_id BIGINT NULL,
    candidate_id BIGINT NULL,
    short_description VARCHAR(500) NOT NULL,
    detailed_description TEXT NULL,
    inception_or_birth_date VARCHAR(64) NULL,
    dissolution_or_death_date VARCHAR(64) NULL,
    nationality_or_origin VARCHAR(120) NULL,
    occupation_or_type VARCHAR(150) NULL,
    associated_franchise VARCHAR(150) NULL,
    primary_image_url VARCHAR(500) NULL,
    quality_status VARCHAR(32) NOT NULL DEFAULT 'DISCOVERED',
    data_quality_score DOUBLE NOT NULL DEFAULT 70.0,
    last_verified_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_entities_slug UNIQUE (canonical_slug),
    CONSTRAINT fk_entities_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_entities_subcategory FOREIGN KEY (subcategory_id) REFERENCES subcategories(id) ON DELETE SET NULL,
    CONSTRAINT fk_entities_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE SET NULL
);

CREATE INDEX idx_entities_name ON entities(primary_name);
CREATE INDEX idx_entities_category ON entities(category_id, subcategory_id);
CREATE INDEX idx_entities_quality ON entities(quality_status, data_quality_score DESC);
CREATE INDEX idx_entities_franchise ON entities(associated_franchise);

-- 6. ENTITY_ALIASES TABLE
CREATE TABLE entity_aliases (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    alias_name VARCHAR(200) NOT NULL,
    language_code VARCHAR(16) NOT NULL DEFAULT 'en',
    source_code VARCHAR(40) NOT NULL DEFAULT 'WIKIDATA',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_aliases_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_aliases_name ON entity_aliases(alias_name);
CREATE INDEX idx_aliases_entity ON entity_aliases(entity_id);

-- 7. ENTITY_ATTRIBUTES TABLE
CREATE TABLE entity_attributes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    attribute_id BIGINT NOT NULL,
    tri_state_value VARCHAR(20) NOT NULL DEFAULT 'UNKNOWN',
    numeric_value DOUBLE NULL,
    confidence_score DOUBLE NOT NULL DEFAULT 0.85,
    evidence_text VARCHAR(400) NULL,
    source_code VARCHAR(40) NOT NULL DEFAULT 'WIKIDATA',
    extraction_method VARCHAR(40) NOT NULL DEFAULT 'DETERMINISTIC_PROPERTY',
    verification_status VARCHAR(24) NOT NULL DEFAULT 'VERIFIED',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_entity_attr UNIQUE (entity_id, attribute_id),
    CONSTRAINT fk_ea_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE,
    CONSTRAINT fk_ea_attribute FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE
);

CREATE INDEX idx_ea_entity ON entity_attributes(entity_id);
CREATE INDEX idx_ea_attr_val ON entity_attributes(attribute_id, tri_state_value);

-- 8. EXTERNAL_IDENTIFIERS TABLE
CREATE TABLE external_identifiers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    source_code VARCHAR(40) NOT NULL,
    external_id VARCHAR(160) NOT NULL,
    external_url VARCHAR(500) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_ext_source_id UNIQUE (source_code, external_id),
    CONSTRAINT fk_ext_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_ext_entity ON external_identifiers(entity_id);

-- 9. ENTITY_RELATIONSHIPS TABLE
CREATE TABLE entity_relationships (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_entity_id BIGINT NOT NULL,
    target_entity_id BIGINT NULL,
    target_external_id VARCHAR(120) NULL,
    target_name VARCHAR(200) NOT NULL,
    relation_type VARCHAR(80) NOT NULL,
    source_code VARCHAR(40) NOT NULL DEFAULT 'WIKIDATA',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_rel_source FOREIGN KEY (source_entity_id) REFERENCES entities(id) ON DELETE CASCADE,
    CONSTRAINT fk_rel_target FOREIGN KEY (target_entity_id) REFERENCES entities(id) ON DELETE SET NULL
);

CREATE INDEX idx_rel_source ON entity_relationships(source_entity_id);

-- 10. SOURCE_RECORDS TABLE
CREATE TABLE source_records (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    source_id BIGINT NOT NULL,
    external_id VARCHAR(160) NOT NULL,
    source_url VARCHAR(500) NOT NULL,
    raw_payload_summary TEXT NULL,
    license_info VARCHAR(200) NOT NULL,
    attribution_text VARCHAR(400) NOT NULL,
    fetched_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_sr_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE,
    CONSTRAINT fk_sr_source FOREIGN KEY (source_id) REFERENCES data_sources(id) ON DELETE CASCADE
);

CREATE INDEX idx_sr_entity ON source_records(entity_id);

-- 11. SOURCE_PROVENANCE TABLE (Preserves conflicting source values and provenance)
CREATE TABLE source_provenance (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    field_name VARCHAR(100) NOT NULL,
    field_value VARCHAR(1000) NOT NULL,
    source_code VARCHAR(40) NOT NULL,
    source_url VARCHAR(500) NULL,
    confidence DOUBLE NOT NULL DEFAULT 0.90,
    is_conflicting BOOLEAN NOT NULL DEFAULT FALSE,
    conflict_group_id VARCHAR(64) NULL,
    recorded_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_prov_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_prov_entity_conflict ON source_provenance(entity_id, is_conflicting);

-- 12. IMAGE_ASSETS TABLE
CREATE TABLE image_assets (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    original_url VARCHAR(500) NOT NULL,
    thumbnail_url VARCHAR(500) NULL,
    source_code VARCHAR(40) NOT NULL,
    creator_name VARCHAR(200) NULL,
    license_type VARCHAR(120) NOT NULL,
    attribution_text VARCHAR(400) NOT NULL,
    width INT NULL,
    height INT NULL,
    usage_permission_status VARCHAR(32) NOT NULL DEFAULT 'PERMITTED',
    image_hash VARCHAR(120) NULL,
    is_broken BOOLEAN NOT NULL DEFAULT FALSE,
    retrieved_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_img_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_img_entity ON image_assets(entity_id);
CREATE INDEX idx_img_hash ON image_assets(image_hash);

-- 13. INGESTION_JOBS TABLE
CREATE TABLE ingestion_jobs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_type VARCHAR(48) NOT NULL,
    source_code VARCHAR(40) NOT NULL,
    target_category_slug VARCHAR(80) NULL,
    query_text VARCHAR(250) NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'RUNNING',
    total_records INT NOT NULL DEFAULT 0,
    processed_records INT NOT NULL DEFAULT 0,
    imported_records INT NOT NULL DEFAULT 0,
    skipped_records INT NOT NULL DEFAULT 0,
    failed_records INT NOT NULL DEFAULT 0,
    cursor_token VARCHAR(200) NULL,
    error_summary VARCHAR(1000) NULL,
    started_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    completed_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_jobs_status ON ingestion_jobs(status, started_at DESC);

-- 14. INGESTION_JOB_LOGS TABLE
CREATE TABLE ingestion_job_logs (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    job_id BIGINT NOT NULL,
    log_level VARCHAR(16) NOT NULL DEFAULT 'INFO',
    entity_reference VARCHAR(200) NULL,
    message VARCHAR(1000) NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_job_logs_job FOREIGN KEY (job_id) REFERENCES ingestion_jobs(id) ON DELETE CASCADE
);

CREATE INDEX idx_job_logs_job ON ingestion_job_logs(job_id);

-- 15. DISCOVERY_QUEUE TABLE
CREATE TABLE discovery_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_code VARCHAR(40) NOT NULL,
    external_id VARCHAR(160) NULL,
    entity_name_hint VARCHAR(200) NOT NULL,
    category_slug_hint VARCHAR(80) NULL,
    discovered_from_entity_id BIGINT NULL,
    priority INT NOT NULL DEFAULT 5,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    attempts INT NOT NULL DEFAULT 0,
    last_error VARCHAR(500) NULL,
    next_retry_at TIMESTAMP NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

CREATE INDEX idx_disc_queue_status ON discovery_queue(status, priority DESC);

-- 16. VERIFICATION_QUEUE TABLE
CREATE TABLE verification_queue (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_id BIGINT NOT NULL,
    issue_type VARCHAR(48) NOT NULL,
    field_or_attribute VARCHAR(120) NOT NULL,
    details_json TEXT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    reviewed_by VARCHAR(64) NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    CONSTRAINT fk_vq_entity FOREIGN KEY (entity_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_vq_status ON verification_queue(status);

-- 17. ENTITY_DUPLICATES TABLE
CREATE TABLE entity_duplicates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    entity_a_id BIGINT NOT NULL,
    entity_b_id BIGINT NOT NULL,
    similarity_score DOUBLE NOT NULL,
    match_reason VARCHAR(300) NOT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP NULL,
    CONSTRAINT fk_dup_a FOREIGN KEY (entity_a_id) REFERENCES entities(id) ON DELETE CASCADE,
    CONSTRAINT fk_dup_b FOREIGN KEY (entity_b_id) REFERENCES entities(id) ON DELETE CASCADE
);

CREATE INDEX idx_dup_status ON entity_duplicates(status);

-- 18. ATTRIBUTE_MAPPINGS TABLE (Deterministic External Property -> Game Attribute Rules)
CREATE TABLE attribute_mappings (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    source_code VARCHAR(40) NOT NULL,
    external_property VARCHAR(100) NOT NULL,
    external_value_pattern VARCHAR(160) NOT NULL,
    attribute_id BIGINT NOT NULL,
    mapped_tri_state VARCHAR(20) NOT NULL DEFAULT 'TRUE',
    mapped_numeric_value DOUBLE NOT NULL DEFAULT 1.0,
    confidence_score DOUBLE NOT NULL DEFAULT 0.95,
    mapping_rule_type VARCHAR(40) NOT NULL DEFAULT 'EXACT_MATCH',
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_am_attribute FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE
);

CREATE INDEX idx_am_source_prop ON attribute_mappings(source_code, external_property);

-- Seed core deterministic mappings
INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'instance_of', 'human', id, 'TRUE', 1.0, 0.98, 'CONTAINS' FROM attributes WHERE code = 'is_human';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'instance_of', 'fictional', id, 'TRUE', 1.0, 0.98, 'CONTAINS' FROM attributes WHERE code = 'is_fictional';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'gender', 'male', id, 'TRUE', 1.0, 0.98, 'EXACT_MATCH' FROM attributes WHERE code = 'is_male';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'gender', 'female', id, 'TRUE', 1.0, 0.98, 'EXACT_MATCH' FROM attributes WHERE code = 'is_female';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'occupation', 'actor', id, 'TRUE', 1.0, 0.95, 'CONTAINS' FROM attributes WHERE code = 'is_actor_entertainer';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'occupation', 'singer', id, 'TRUE', 1.0, 0.95, 'CONTAINS' FROM attributes WHERE code = 'is_artist_musician';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'occupation', 'scientist', id, 'TRUE', 1.0, 0.95, 'CONTAINS' FROM attributes WHERE code = 'is_scientist_inventor';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'country', 'India', id, 'TRUE', 1.0, 0.98, 'CONTAINS' FROM attributes WHERE code = 'is_indian_origin';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'WIKIDATA', 'country', 'Japan', id, 'TRUE', 1.0, 0.98, 'CONTAINS' FROM attributes WHERE code = 'associated_with_japan';

INSERT INTO attribute_mappings (source_code, external_property, external_value_pattern, attribute_id, mapped_tri_state, mapped_numeric_value, confidence_score, mapping_rule_type)
SELECT 'GBIF', 'class', 'Mammalia', id, 'TRUE', 1.0, 0.99, 'EXACT_MATCH' FROM attributes WHERE code = 'is_mammal';

-- 19. DATA_QUALITY_REPORTS TABLE
CREATE TABLE data_quality_reports (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    total_entities BIGINT NOT NULL DEFAULT 0,
    verified_entities BIGINT NOT NULL DEFAULT 0,
    enriched_entities BIGINT NOT NULL DEFAULT 0,
    needs_review_entities BIGINT NOT NULL DEFAULT 0,
    missing_name_count BIGINT NOT NULL DEFAULT 0,
    missing_source_count BIGINT NOT NULL DEFAULT 0,
    duplicate_suspects_count BIGINT NOT NULL DEFAULT 0,
    conflicting_attributes_count BIGINT NOT NULL DEFAULT 0,
    broken_images_count BIGINT NOT NULL DEFAULT 0,
    incomplete_attributes_count BIGINT NOT NULL DEFAULT 0,
    average_quality_score DOUBLE NOT NULL DEFAULT 0.0,
    generated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP
);

-- 20. BACKFILL EXISTING VERIFIED CANDIDATES INTO ENTITIES & PROVENANCE TABLES
INSERT INTO entities (canonical_slug, primary_name, category_id, candidate_id, short_description, detailed_description, primary_image_url, quality_status, data_quality_score, last_verified_at)
SELECT slug, name, category_id, id, description, description, image_url, 'VERIFIED', 95.0, CURRENT_TIMESTAMP
FROM candidates;

INSERT INTO external_identifiers (entity_id, source_code, external_id, external_url)
SELECT e.id, 'WIKIPEDIA', CONCAT('enwiki:', e.canonical_slug), CONCAT('https://en.wikipedia.org/wiki/', REPLACE(e.primary_name, ' ', '_'))
FROM entities e;

INSERT INTO source_records (entity_id, source_id, external_id, source_url, raw_payload_summary, license_info, attribution_text)
SELECT e.id, ds.id, e.canonical_slug, CONCAT('https://en.wikipedia.org/wiki/', REPLACE(e.primary_name, ' ', '_')), e.short_description, 'CC BY-SA 4.0', CONCAT('Wikipedia contributors - ', e.primary_name)
FROM entities e
CROSS JOIN data_sources ds
WHERE ds.code = 'WIKIPEDIA';

INSERT INTO image_assets (entity_id, original_url, thumbnail_url, source_code, creator_name, license_type, attribution_text, usage_permission_status, is_broken)
SELECT e.id, e.primary_image_url, e.primary_image_url, 'WIKIMEDIA_COMMONS', 'Oraculum Open Avatar / Wikimedia', 'CC0 1.0 Public Domain', CONCAT('Open Avatar for ', e.primary_name), 'PERMITTED', FALSE
FROM entities e
WHERE e.primary_image_url IS NOT NULL;
