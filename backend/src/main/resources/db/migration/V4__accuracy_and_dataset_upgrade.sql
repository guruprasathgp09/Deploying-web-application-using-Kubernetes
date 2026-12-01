-- ============================================================================
-- V4__accuracy_and_dataset_upgrade.sql
-- ORACULUM — High-Precision Discriminative Attributes & Expanded Global Dataset
-- ============================================================================

-- 1. INSERT 20 HIGH-PRECISION DISCRIMINATIVE ATTRIBUTES & QUESTIONS
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('plays_football_soccer', 'Football / Soccer Player', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this athlete famous for playing professional football (soccer)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'plays_football_soccer';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('plays_basketball_other_sport', 'Basketball, Tennis, F1 or Track Athlete', NULL, 1.9);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this athlete famous for basketball, tennis, Formula 1, or Olympic track and field?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'plays_basketball_other_sport';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('won_world_cup_championship', 'World Cup or Olympic Gold Winner', NULL, 1.7);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Has this athlete won a FIFA World Cup, Cricket World Cup, or Olympic Gold medal?', NULL, 1.7, 0, TRUE FROM attributes WHERE code = 'won_world_cup_championship';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_bollywood_hindi_star', 'Hindi / Bollywood Cinema Icon', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this person famous primarily from Hindi (Bollywood) cinema?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_bollywood_hindi_star';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_tamil_cinema_icon', 'Tamil Cinema (Kollywood) Icon', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this person a star, director, or composer primarily famous in Tamil cinema (Kollywood)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_tamil_cinema_icon';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_malayalam_cinema_icon', 'Malayalam Cinema (Mollywood) Icon', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this person a star or icon of Malayalam cinema (Mollywood)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_malayalam_cinema_icon';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_telugu_cinema_icon', 'Telugu Cinema (Tollywood) Icon', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this person a star, director, or character from Telugu cinema (Tollywood)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_telugu_cinema_icon';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_youtuber_content_creator', 'YouTuber or Internet Creator', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this person famous primarily as a YouTuber, streamer, or digital content creator?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_youtuber_content_creator';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('can_climb_walls_webs', 'Wall-Crawler / Web-Shooter', NULL, 2.1);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Can this character climb walls or shoot spider-webs?', NULL, 2.1, 0, TRUE FROM attributes WHERE code = 'can_climb_walls_webs';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('uses_magic_sorcery', 'Uses Magic, Spells, or Sorcery', NULL, 1.9);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Does this character cast spells or practice magic, witchcraft, or sorcery?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'uses_magic_sorcery';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_mutant_xmen', 'Mutant / X-Men Member', NULL, 1.9);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this character a genetic mutant or member of the X-Men?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'is_mutant_xmen';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_pirate_ninja_shinobi', 'Pirate or Ninja / Shinobi', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this character a pirate or a ninja (shinobi)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_pirate_ninja_shinobi';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('hunts_demons_curses_titans', 'Fights Demons, Curses, or Titans', NULL, 1.9);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Does this character specifically fight demons, cursed spirits, or giant Titans?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'hunts_demons_curses_titans';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_associated_with_gotham', 'Associated with Gotham City', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this character specifically from or associated with Gotham City?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_associated_with_gotham';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_feline_cat_family', 'Feline / Cat Family', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Does this animal belong to the cat / feline family (such as a lion, tiger, or domestic cat)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_feline_cat_family';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_canine_dog_family', 'Canine / Dog Family', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Does this animal belong to the dog / canine family?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_canine_dog_family';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_bird_feathered', 'Feathered Bird / Avian', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this creature a bird with feathers, wings, and a beak?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_bird_feathered';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_reptile_dinosaur', 'Reptile, Snake, or Dinosaur', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this creature a cold-blooded reptile, snake, or prehistoric dinosaur?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_reptile_dinosaur';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_two_wheeled', 'Two-Wheeled Vehicle', NULL, 2);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Does this vehicle have exactly two wheels (such as a motorcycle or bicycle)?', NULL, 2, 0, TRUE FROM attributes WHERE code = 'is_two_wheeled';
INSERT INTO attributes (code, name, category_hint, weight) VALUES ('is_portable_handheld', 'Handheld / Pocket-Sized Object', NULL, 1.9);
INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active) SELECT id, 'Is this object small enough to hold in one hand or carry in a pocket?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'is_portable_handheld';

-- 2. BACKFILL DEFAULT 0.0 VALUES FOR ALL NEW ATTRIBUTES ON EXISTING CANDIDATES (SO COVERAGE IS 100%)
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.90, 5
FROM candidates c
CROSS JOIN attributes a
WHERE NOT EXISTS (
    SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id
);

-- 3. APPLY SPECIFIC TRAIT REFINEMENTS TO EXISTING CANDIDATES
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'spider-man') AND attribute_id = (SELECT id FROM attributes WHERE code = 'can_climb_walls_webs');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'batman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_associated_with_gotham');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-joker') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_associated_with_gotham');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'wolverine') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_mutant_xmen');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deadpool') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_mutant_xmen');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'doctor-strange') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'scarlet-witch') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'harry-potter') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'harry-potter') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_book_or_literature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'gandalf') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'gandalf') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_book_or_literature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'elsa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'jack-sparrow') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'naruto-uzumaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'monkey-d-luffy') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'roronoa-zoro') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'satoru-gojo') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tanjiro-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eren-yeager') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'levi-ackerman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lionel-messi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_football_soccer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lionel-messi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'cristiano-ronaldo') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_football_soccer');
UPDATE candidate_attributes SET attribute_value = 0.25, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'cristiano-ronaldo') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lebron-james') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lebron-james') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'serena-williams') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'serena-williams') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mahatma-gandhi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'african-lion') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_feline_cat_family');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'domestic-cat') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_feline_cat_family');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'golden-retriever-dog') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_canine_dog_family');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bald-eagle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bird_feathered');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'emperor-penguin') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bird_feathered');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tyrannosaurus-rex') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_reptile_dinosaur');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mountain-bicycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_two_wheeled');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'smartphone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_portable_handheld');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'coffee-mug') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_portable_handheld');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'wristwatch') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_portable_handheld');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'digital-camera') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_portable_handheld');

-- 4. INSERT 55 NEW HIGH-DEMAND CANDIDATES & FULL ATTRIBUTE MATRICES
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Virat Kohli', 'virat-kohli', (SELECT id FROM categories WHERE slug = 'sports'), 'Legendary Indian international cricketer, former national captain, and record-breaking run-scorer known as King Kohli.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=viratkohli', 98, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'virat-kohli');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'virat-kohli'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_cricket_related');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'virat-kohli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'MS Dhoni', 'ms-dhoni', (SELECT id FROM categories WHERE slug = 'sports'), 'Mahendra Singh Dhoni (Captain Cool), legendary Indian wicket-keeper captain who led India to three ICC trophies and Chennai Super Kings to five IPL titles.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=msdhoni', 98, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'ms-dhoni');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'ms-dhoni'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_cricket_related');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ms-dhoni') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_red_or_gold_colored');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Sachin Tendulkar', 'sachin-tendulkar', (SELECT id FROM categories WHERE slug = 'sports'), 'The God of Cricket and Master Blaster from India who scored 100 international centuries and won the 2011 Cricket World Cup.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=sachintendulkar', 98, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'sachin-tendulkar');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'sachin-tendulkar'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_cricket_related');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sachin-tendulkar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Rohit Sharma', 'rohit-sharma', (SELECT id FROM categories WHERE slug = 'sports'), 'Indian cricket team captain known as the Hitman, holder of the highest individual ODI score (264) and T20 World Cup-winning captain.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=rohitsharma', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'rohit-sharma');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'rohit-sharma'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_cricket_related');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'rohit-sharma') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Neeraj Chopra', 'neeraj-chopra', (SELECT id FROM categories WHERE slug = 'sports'), 'Indian track and field athlete and reigning Olympic and World champion in the mens javelin throw.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=neerajchopra', 92, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'neeraj-chopra');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'neeraj-chopra'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'neeraj-chopra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Viswanathan Anand', 'viswanathan-anand', (SELECT id FROM categories WHERE slug = 'sports'), 'Indian chess grandmaster and five-time World Chess Champion known as the Lightning Kid from Chennai.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=viswanathananand', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'viswanathan-anand');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'viswanathan-anand'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'viswanathan-anand') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Kylian Mbappe', 'kylian-mbappe', (SELECT id FROM categories WHERE slug = 'sports'), 'French football superstar and 2018 FIFA World Cup winner renowned for his blistering speed and goalscoring.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=kylianmbappe', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'kylian-mbappe');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'kylian-mbappe'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_football_soccer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kylian-mbappe') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Michael Jordan', 'michael-jordan', (SELECT id FROM categories WHERE slug = 'sports'), 'Six-time NBA champion with the Chicago Bulls and global basketball icon behind the Air Jordan brand.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=michaeljordan', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'michael-jordan');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'michael-jordan'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tech_billionaire');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'michael-jordan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_red_or_gold_colored');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Usain Bolt', 'usain-bolt', (SELECT id FROM categories WHERE slug = 'sports'), 'Jamaican sprinter and eight-time Olympic gold medalist holding the world records in the 100m and 200m.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=usainbolt', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'usain-bolt');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'usain-bolt'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'usain-bolt') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Max Verstappen', 'max-verstappen', (SELECT id FROM categories WHERE slug = 'sports'), 'Dutch Red Bull Racing driver and multi-time Formula 1 World Drivers Champion.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=maxverstappen', 92, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'max-verstappen');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'max-verstappen'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'plays_basketball_other_sport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'won_world_cup_championship');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 0.25, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'max-verstappen') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_vehicle_transport');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Shah Rukh Khan', 'shah-rukh-khan', (SELECT id FROM categories WHERE slug = 'celebrities'), 'King Khan (SRK), the Badshah of Bollywood and one of the most successful film stars in global cinema history.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=shahrukhkhan', 98, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'shah-rukh-khan');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'shah-rukh-khan'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bollywood_hindi_star');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'shah-rukh-khan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tech_billionaire');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Thalapathy Vijay', 'thalapathy-vijay', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Iconic Tamil cinema superstar, dancer, playback singer, and political leader known to millions of fans as Thalapathy.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=thalapathyvijay', 97, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'thalapathy-vijay');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'thalapathy-vijay'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tamil_cinema_icon');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'thalapathy-vijay') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Kamal Haasan', 'kamal-haasan', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Ulaganayagan, legendary Indian actor, filmmaker, screenwriter, and versatility pioneer in Tamil and Indian cinema.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=kamalhaasan', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'kamal-haasan');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'kamal-haasan'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tamil_cinema_icon');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kamal-haasan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Mohanlal', 'mohanlal', (SELECT id FROM categories WHERE slug = 'celebrities'), 'The Complete Actor (Lalettan), legendary Indian actor and producer predominantly celebrated in Malayalam cinema.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=mohanlal', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'mohanlal');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'mohanlal'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mohanlal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_malayalam_cinema_icon');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Mammootty', 'mammootty', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Megastar of Malayalam cinema, three-time National Film Award winner for Best Actor with over 400 films.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=mammootty', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'mammootty');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'mammootty'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_malayalam_cinema_icon');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mammootty') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_spiky_distinct_hair');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Allu Arjun', 'allu-arjun', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Icon Star of Telugu cinema, National Award-winning actor famed for Pushpa: The Rise and extraordinary dance skills.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=alluarjun', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'allu-arjun');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'allu-arjun'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'allu-arjun') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_telugu_cinema_icon');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Prabhas', 'prabhas', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Pan-Indian Rebel Star of Telugu cinema who headlined the blockbuster Baahubali franchise, Salaar, and Kalki 2898 AD.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=prabhas', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'prabhas');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'prabhas'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_telugu_cinema_icon');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'prabhas') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'A. R. Rahman', 'a-r-rahman', (SELECT id FROM categories WHERE slug = 'celebrities'), 'The Mozart of Madras, two-time Academy Award and Grammy-winning Indian composer, singer, and music producer.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=arrahman', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'a-r-rahman');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'a-r-rahman'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_artist_musician');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'a-r-rahman') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tamil_cinema_icon');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Amitabh Bachchan', 'amitabh-bachchan', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Big B / Shahenshah of Bollywood, towering legend of Indian cinema with a career spanning over five decades.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=amitabhbachchan', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'amitabh-bachchan');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'amitabh-bachchan'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bollywood_hindi_star');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amitabh-bachchan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Deepika Padukone', 'deepika-padukone', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Leading Indian actress of Hindi cinema starring in Padmaavat, Chennai Express, Pathaan, and Kalki 2898 AD.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=deepikapadukone', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'deepika-padukone');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'deepika-padukone'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_female');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'deepika-padukone') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bollywood_hindi_star');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Ajith Kumar', 'ajith-kumar', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Popular Tamil cinema star (Thala / AK) and professional motorsport racing driver.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=ajithkumar', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'ajith-kumar');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'ajith-kumar'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_athlete_sports');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ajith-kumar') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tamil_cinema_icon');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'S. S. Rajamouli', 's-s-rajamouli', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Visionary Indian film director of Telugu and pan-Indian epics including Baahubali and the Oscar-winning RRR.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=ssrajamouli', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 's-s-rajamouli');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 's-s-rajamouli'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_telugu_cinema_icon');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 's-s-rajamouli') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'MrBeast (Jimmy Donaldson)', 'mrbeast', (SELECT id FROM categories WHERE slug = 'celebrities'), 'American YouTuber, philanthropist, and entrepreneur with the most-subscribed channel on YouTube.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=mrbeast', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'mrbeast');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'mrbeast'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_youtuber_content_creator');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tech_billionaire');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mrbeast') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'PewDiePie (Felix Kjellberg)', 'pewdiepie', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Swedish YouTuber and gaming creator who held the title of most-subscribed individual creator for nearly a decade.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=pewdiepie', 93, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'pewdiepie');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'pewdiepie'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_youtuber_content_creator');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'pewdiepie') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Eminem', 'eminem', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Marshall Mathers (Slim Shady), legendary American rapper and record producer behind Lose Yourself and Stan.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=eminem', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'eminem');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'eminem'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_artist_musician');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eminem') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Tom Cruise', 'tom-cruise', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Hollywood action superstar famous for performing his own death-defying stunts in Mission: Impossible and Top Gun.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=tomcruise', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'tom-cruise');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'tom-cruise'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_actor_entertainer');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'can_fly');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'tom-cruise') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'APJ Abdul Kalam', 'apj-abdul-kalam', (SELECT id FROM categories WHERE slug = 'historical-figures'), 'The Missile Man of India, aerospace scientist and beloved 11th President of India.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=apjabdulkalam', 97, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'apj-abdul-kalam');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'apj-abdul-kalam'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_scientist_inventor');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'apj-abdul-kalam') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_spiky_distinct_hair');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Narendra Modi', 'narendra-modi', (SELECT id FROM categories WHERE slug = 'celebrities'), 'Prime Minister of India serving since 2014 and former Chief Minister of Gujarat.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=narendramodi', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'narendra-modi');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'narendra-modi'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alive_today');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'narendra-modi') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Srinivasa Ramanujan', 'srinivasa-ramanujan', (SELECT id FROM categories WHERE slug = 'historical-figures'), 'Self-taught Indian mathematical genius who made extraordinary contributions to number theory, infinite series, and continued fractions.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=srinivasaramanujan', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'srinivasa-ramanujan');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'srinivasa-ramanujan'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_scientist_inventor');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'srinivasa-ramanujan') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Chhatrapati Shivaji Maharaj', 'chhatrapati-shivaji-maharaj', (SELECT id FROM categories WHERE slug = 'historical-figures'), '17th-century Indian warrior king who founded the Maratha Empire and pioneered guerrilla warfare (Ganimi Kava).', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=chhatrapatishivajimaharaj', 96, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'chhatrapati-shivaji-maharaj'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_royal_noble');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'chhatrapati-shivaji-maharaj') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Raja Raja Chola I', 'raja-raja-chola-i', (SELECT id FROM categories WHERE slug = 'historical-figures'), 'Imperial Chola emperor of South India who built the Brihadisvara Temple at Thanjavur and expanded maritime trade across Asia.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=rajarajacholai', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'raja-raja-chola-i');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'raja-raja-chola-i'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_royal_noble');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'raja-raja-chola-i') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Stephen Hawking', 'stephen-hawking', (SELECT id FROM categories WHERE slug = 'historical-figures'), 'British theoretical physicist, cosmologist, and author of A Brief History of Time who studied black holes and Hawking radiation.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=stephenhawking', 93, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'stephen-hawking');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'stephen-hawking'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_scientist_inventor');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'stephen-hawking') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_book_or_literature');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Steve Jobs', 'steve-jobs', (SELECT id FROM categories WHERE slug = 'historical-figures'), 'Co-founder of Apple Inc. and pioneer of the personal computer, iPod, iPhone, and Pixar.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=stevejobs', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'steve-jobs');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'steve-jobs'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_historical_figure');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_scientist_inventor');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_tech_billionaire');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_americas');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'steve-jobs') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Sasuke Uchiha', 'sasuke-uchiha', (SELECT id FROM categories WHERE slug = 'anime'), 'Prodigy ninja of the Uchiha clan in Naruto who wields the Sharingan, Rinnegan, Chidori, and a katana.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=sasukeuchiha', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'sasuke-uchiha');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'sasuke-uchiha'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_child_teenager');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_spiky_distinct_hair');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'sasuke-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Kakashi Hatake', 'kakashi-hatake', (SELECT id FROM categories WHERE slug = 'anime'), 'The Copy Ninja and Sixth Hokage in Naruto, famous for his face mask, silver spiky hair, and Sharingan eye.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=kakashihatake', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'kakashi-hatake');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'kakashi-hatake'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_mask_helmet');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_spiky_distinct_hair');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'kakashi-hatake') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Itachi Uchiha', 'itachi-uchiha', (SELECT id FROM categories WHERE slug = 'anime'), 'Rogue ninja of the Akatsuki in Naruto and older brother of Sasuke who mastered Mangekyo Sharingan genjutsu.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=itachiuchiha', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'itachi-uchiha');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'itachi-uchiha'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_villain');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_cape');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_pirate_ninja_shinobi');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'itachi-uchiha') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Ryomen Sukuna', 'ryomen-sukuna', (SELECT id FROM categories WHERE slug = 'anime'), 'The King of Curses in Jujutsu Kaisen, an ancient four-armed sorcerer and supreme antagonist incarnated in Yuji Itadori.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=ryomensukuna', 93, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'ryomen-sukuna');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'ryomen-sukuna'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_villain');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_royal_noble');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alien_nonhuman_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ryomen-sukuna') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Nezuko Kamado', 'nezuko-kamado', (SELECT id FROM categories WHERE slug = 'anime'), 'Tanjiros younger sister in Demon Slayer who was turned into a demon and wears a bamboo muzzle while protecting humans.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=nezukokamado', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'nezuko-kamado');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'nezuko-kamado'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_female');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_mask_helmet');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_child_teenager');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'nezuko-kamado') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Ichigo Kurosaki', 'ichigo-kurosaki', (SELECT id FROM categories WHERE slug = 'anime'), 'Orange-haired teenager in Bleach who obtains Soul Reaper powers and wields the giant Zanpakuto sword Zangetsu.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=ichigokurosaki', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'ichigo-kurosaki');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'ichigo-kurosaki'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_anime');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_cape');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'associated_with_japan');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_child_teenager');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_spiky_distinct_hair');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'hunts_demons_curses_titans');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_red_or_gold_colored');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'ichigo-kurosaki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Loki', 'loki', (SELECT id FROM categories WHERE slug = 'superheroes'), 'Asgardian God of Mischief and brother of Thor in Marvel who uses illusions, shapeshifting, and sorcery.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=loki', 93, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'loki');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'loki'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_villain');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_marvel');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_mask_helmet');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_cape');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_royal_noble');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alien_nonhuman_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'loki') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_mythological_folklore');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Venom', 'venom', (SELECT id FROM categories WHERE slug = 'superheroes'), 'Sentient black alien symbiote from Marvel that bonds with journalist Eddie Brock to form a fanged anti-hero.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=venom', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'venom');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'venom'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_superhero');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_villain');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_marvel');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_alien_nonhuman_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'can_climb_walls_webs');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'venom') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Amarendra Baahubali', 'amarendra-baahubali', (SELECT id FROM categories WHERE slug = 'movies'), 'Heroic warrior prince of Mahishmati from S. S. Rajamoulis epic Indian film franchise Baahubali.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=amarendrabaahubali', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'amarendra-baahubali');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'amarendra-baahubali'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_cape');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_weapon_sword');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_royal_noble');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_leader_ruler');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'amarendra-baahubali') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_telugu_cinema_icon');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Hermione Granger', 'hermione-granger', (SELECT id FROM categories WHERE slug = 'movies'), 'Brilliant muggle-born witch at Hogwarts and best friend of Harry Potter and Ron Weasley.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=hermionegranger', 92, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'hermione-granger');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'hermione-granger'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_female');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_child_teenager');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_detective_genius');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hermione-granger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_book_or_literature');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Lord Voldemort', 'lord-voldemort', (SELECT id FROM categories WHERE slug = 'movies'), 'Tom Marvolo Riddle, the Dark Lord of the Harry Potter universe who split his soul into Horcruxes.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=lordvoldemort', 92, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'lord-voldemort');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'lord-voldemort'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_male');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_villain');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_movie');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_superpowers');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_cape');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_magic_sorcery');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'lord-voldemort') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_dark_black_themed');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Bengal Tiger', 'bengal-tiger', (SELECT id FROM categories WHERE slug = 'animals'), 'Magnificent orange-and-black striped apex predator native to the Indian subcontinent and the national animal of India.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=bengaltiger', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'bengal-tiger');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'bengal-tiger'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_animal_creature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_mammal');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_predator_carnivore');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_feline_cat_family');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'bengal-tiger') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_red_or_gold_colored');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'King Cobra', 'king-cobra', (SELECT id FROM categories WHERE slug = 'animals'), 'Worlds longest venomous snake native to South and Southeast Asia, iconic for its intimidating hood.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=kingcobra', 90, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'king-cobra');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'king-cobra'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_animal_creature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_predator_carnivore');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'king-cobra') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_reptile_dinosaur');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Indian Peafowl (Peacock)', 'indian-peacock', (SELECT id FROM categories WHERE slug = 'animals'), 'Iridescent blue-and-green bird famed for its extravagant eye-spotted tail feathers and status as Indias national bird.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=indianpeacock', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'indian-peacock');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'indian-peacock'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0.75, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'can_fly');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_animal_creature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'indian-peacock') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_bird_feathered');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Royal Enfield Bullet (Motorcycle)', 'royal-enfield-motorcycle', (SELECT id FROM categories WHERE slug = 'vehicles'), 'Iconic classic cruiser motorcycle renowned for its thumping engine and timeless heritage on Indian roads.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=royalenfieldmotorcycle', 91, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'royal-enfield-motorcycle');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'royal-enfield-motorcycle'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_vehicle_transport');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_wheels');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'uses_electricity_electronics');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'royal-enfield-motorcycle') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_two_wheeled');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Taj Mahal', 'taj-mahal', (SELECT id FROM categories WHERE slug = 'geography-history'), 'Ivory-white marble mausoleum on the banks of the Yamuna river in Agra, India, commissioned by Mughal emperor Shah Jahan.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=tajmahal', 97, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'taj-mahal');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'taj-mahal'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_place_or_monument');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'taj-mahal') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Mount Everest', 'mount-everest', (SELECT id FROM categories WHERE slug = 'geography-history'), 'Earths highest mountain above sea level (8,848.86 m), located in the Mahalangur Himal sub-range of the Himalayas.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=mounteverest', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'mount-everest');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'mount-everest'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_place_or_monument');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_natural_landmark');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'mount-everest') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Eiffel Tower', 'eiffel-tower', (SELECT id FROM categories WHERE slug = 'geography-history'), 'Wrought-iron lattice tower on the Champ de Mars in Paris, France, built in 1889.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=eiffeltower', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'eiffel-tower');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'eiffel-tower'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'from_europe_uk');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_place_or_monument');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'eiffel-tower') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Brihadisvara Temple (Thanjavur)', 'brihadisvara-temple', (SELECT id FROM categories WHERE slug = 'geography-history'), 'UNESCO World Heritage Chola granite temple in Thanjavur, Tamil Nadu, built by Emperor Raja Raja Chola I in 1010 CE.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=brihadisvaratemple', 92, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'brihadisvara-temple');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'brihadisvara-temple'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_place_or_monument');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'brihadisvara-temple') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_large_giant_scale');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Hyderabadi Biryani', 'hyderabadi-biryani', (SELECT id FROM categories WHERE slug = 'culture-knowledge'), 'Aromatic South Asian mixed rice dish made with basmati rice, spices, and marinated meat or vegetables.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=hyderabadibiryani', 95, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'hyderabadi-biryani');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'hyderabadi-biryani'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_musical_or_kitchen');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'hyderabadi-biryani') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_food_or_cuisine');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'Masala Dosa', 'masala-dosa', (SELECT id FROM categories WHERE slug = 'culture-knowledge'), 'Crispy fermented rice-and-lentil South Indian crepe stuffed with spiced potato masala and served with chutney and sambar.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=masaladosa', 93, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'masala-dosa');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'masala-dosa'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_musical_or_kitchen');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_south_indian_cinema');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'masala-dosa') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_food_or_cuisine');
INSERT INTO candidates (name, slug, category_id, description, image_url, popularity_score, times_guessed, times_correct, is_verified)
SELECT 'The Mahabharata', 'the-mahabharata', (SELECT id FROM categories WHERE slug = 'culture-knowledge'), 'Ancient Sanskrit epic of India narrating the Kurukshetra War between the Pandavas and Kauravas and containing the Bhagavad Gita.', 'https://api.dicebear.com/9.x/bottts-neutral/svg?seed=themahabharata', 94, 0, 0, TRUE
WHERE NOT EXISTS (SELECT 1 FROM candidates WHERE slug = 'the-mahabharata');
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE c.slug = 'the-mahabharata'
  AND NOT EXISTS (SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id);
UPDATE candidate_attributes SET attribute_value = 0.5, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_fictional');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_living_being');
UPDATE candidate_attributes SET attribute_value = 0, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_human');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'lived_before_1900');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_indian_origin');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_book_or_literature');
UPDATE candidate_attributes SET attribute_value = 1, confidence = 0.98 WHERE candidate_id = (SELECT id FROM candidates WHERE slug = 'the-mahabharata') AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_mythological_folklore');

-- 5. SYNC NEW CANDIDATES INTO GKE ENTITIES TABLE
INSERT INTO entities (canonical_slug, primary_name, category_id, candidate_id, short_description, detailed_description, primary_image_url, quality_status, data_quality_score, last_verified_at)
SELECT c.slug, c.name, c.category_id, c.id, c.description, c.description, c.image_url, 'VERIFIED', 96.0, CURRENT_TIMESTAMP
FROM candidates c
WHERE NOT EXISTS (SELECT 1 FROM entities e WHERE e.canonical_slug = c.slug);
