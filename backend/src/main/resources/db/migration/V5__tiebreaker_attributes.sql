-- ============================================================================
-- V5__tiebreaker_attributes.sql
-- ORACULUM — Sibling Candidate Tie-Breaker Attributes & Signatures
-- ============================================================================

INSERT INTO attributes (code, name, category_hint, weight) VALUES
('is_currently_retired', 'Retired from Professional Sport', 'sports', 2.0),
('is_wicketkeeper_or_goalkeeper', 'Wicket-Keeper or Goalkeeper', 'sports', 2.1),
('wears_number_18_or_7_or_10', 'Wears Iconic Jersey Number 10', 'sports', 2.0),
('wears_jersey_number_7', 'Wears Iconic Jersey Number 7', 'sports', 2.0),
('is_associated_with_rcb_or_delhi', 'Associated with RCB / Bengaluru or Delhi', 'sports', 2.1),
('entered_active_politics_party', 'Founded Political Party / Active in Politics', 'celebrities', 2.0),
('known_as_superstar_since_1970s', 'Veteran Cinema Icon Since 1970s/1980s', 'celebrities', 1.9),
('has_facial_beard_mustache', 'Signature Beard or Mustache', 'general', 1.7);

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Has this athlete or sports legend officially retired from international competition?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'is_currently_retired';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this player famous as a wicket-keeper (in cricket) or goalkeeper?', NULL, 2.1, 0, TRUE FROM attributes WHERE code = 'is_wicketkeeper_or_goalkeeper';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this athlete famous for wearing jersey number 10 (such as Sachin Tendulkar or Lionel Messi)?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'wears_number_18_or_7_or_10';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this athlete iconic for wearing jersey number 7 (such as MS Dhoni or Cristiano Ronaldo)?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'wears_jersey_number_7';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Is this cricketer famously associated with Royal Challengers Bengaluru (RCB) or Delhi?', NULL, 2.1, 0, TRUE FROM attributes WHERE code = 'is_associated_with_rcb_or_delhi';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Has this cinema star founded a political party or entered active politics?', NULL, 2.0, 0, TRUE FROM attributes WHERE code = 'entered_active_politics_party';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Has this actor or legend been a major star since the 1970s or 1980s?', NULL, 1.9, 0, TRUE FROM attributes WHERE code = 'known_as_superstar_since_1970s';

INSERT INTO questions (attribute_id, question_text, category_id, priority_weight, times_asked, active)
SELECT id, 'Does this person or character characteristically sport a full beard or prominent mustache?', NULL, 1.7, 0, TRUE FROM attributes WHERE code = 'has_facial_beard_mustache';

-- Initialize baseline 0.0 for all candidates on the 8 tie-breaker attributes
INSERT INTO candidate_attributes (candidate_id, attribute_id, attribute_value, confidence, sample_count)
SELECT c.id, a.id, 0.0, 0.92, 5
FROM candidates c
CROSS JOIN attributes a
WHERE NOT EXISTS (
    SELECT 1 FROM candidate_attributes ca WHERE ca.candidate_id = c.id AND ca.attribute_id = a.id
);

-- Populate exact tie-breaker values for Cricket & Sports legends
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('sachin-tendulkar', 'ms-dhoni', 'michael-jordan', 'usain-bolt', 'serena-williams')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_currently_retired');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('ms-dhoni')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_wicketkeeper_or_goalkeeper');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('sachin-tendulkar', 'lionel-messi')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_number_18_or_7_or_10');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('ms-dhoni', 'cristiano-ronaldo')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'wears_jersey_number_7');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('virat-kohli')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'is_associated_with_rcb_or_delhi');

-- Populate exact tie-breaker values for Cinema & Public Icons
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('thalapathy-vijay', 'kamal-haasan', 'amitabh-bachchan')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'entered_active_politics_party');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.99 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('kamal-haasan', 'mohanlal', 'mammootty', 'amitabh-bachchan', 'jackie-chan', 'rajinikanth')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'known_as_superstar_since_1970s');
UPDATE candidate_attributes SET attribute_value = 1.0, confidence = 0.98 WHERE candidate_id IN (SELECT id FROM candidates WHERE slug IN ('virat-kohli', 'rohit-sharma', 'mohanlal', 'mammootty', 'allu-arjun', 'prabhas', 'narendra-modi', 'amitabh-bachchan', 'thor', 'doctor-strange', 'wolverine', 'aquaman', 'iron-man', 'kratos', 'super-mario', 'gandalf', 'jack-sparrow', 'john-wick', 'walter-white', 'abraham-lincoln', 'leonardo-da-vinci', 'albert-einstein', 'nikola-tesla', 'chhatrapati-shivaji-maharaj', 'raja-raja-chola-i', 'amarendra-baahubali', 'lebron-james')) AND attribute_id = (SELECT id FROM attributes WHERE code = 'has_facial_beard_mustache');
