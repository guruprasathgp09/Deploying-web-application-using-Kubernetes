-- ============================================================================
-- V1__init_schema.sql
-- ORACULUM — Normalized Relational Schema (11 Tables)
-- Compatible with MySQL 8.0+
-- ============================================================================

-- 1. USERS TABLE
CREATE TABLE users (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(64) NOT NULL,
    email VARCHAR(120) NOT NULL,
    password_hash VARCHAR(255) NOT NULL,
    role VARCHAR(32) NOT NULL DEFAULT 'ROLE_USER',
    enabled BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_users_username UNIQUE (username),
    CONSTRAINT uk_users_email UNIQUE (email)
);

CREATE INDEX idx_users_role ON users(role);

-- 2. CATEGORIES TABLE
CREATE TABLE categories (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    slug VARCHAR(64) NOT NULL,
    name VARCHAR(100) NOT NULL,
    description VARCHAR(500) NOT NULL,
    icon_name VARCHAR(64) NOT NULL DEFAULT 'Sparkles',
    is_custom BOOLEAN NOT NULL DEFAULT FALSE,
    display_order INT NOT NULL DEFAULT 10,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_categories_slug UNIQUE (slug),
    CONSTRAINT uk_categories_name UNIQUE (name)
);

CREATE INDEX idx_categories_active_order ON categories(active, display_order);

-- 3. CANDIDATES TABLE
CREATE TABLE candidates (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    name VARCHAR(150) NOT NULL,
    slug VARCHAR(160) NOT NULL,
    category_id BIGINT NOT NULL,
    description VARCHAR(1000) NOT NULL,
    image_url VARCHAR(500),
    popularity_score DOUBLE NOT NULL DEFAULT 50.0,
    times_guessed BIGINT NOT NULL DEFAULT 0,
    times_correct BIGINT NOT NULL DEFAULT 0,
    is_verified BOOLEAN NOT NULL DEFAULT TRUE,
    created_by_user_id BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_candidates_slug UNIQUE (slug),
    CONSTRAINT fk_candidates_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_candidates_creator FOREIGN KEY (created_by_user_id) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_candidates_category ON candidates(category_id, is_verified);
CREATE INDEX idx_candidates_name ON candidates(name);
CREATE INDEX idx_candidates_popularity ON candidates(popularity_score DESC);

-- 4. ATTRIBUTES TABLE
CREATE TABLE attributes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    code VARCHAR(80) NOT NULL,
    name VARCHAR(150) NOT NULL,
    category_hint VARCHAR(64) NULL,
    weight DOUBLE NOT NULL DEFAULT 1.0,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_attributes_code UNIQUE (code)
);

CREATE INDEX idx_attributes_category_hint ON attributes(category_hint);

-- 5. CANDIDATE_ATTRIBUTES TABLE
CREATE TABLE candidate_attributes (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    candidate_id BIGINT NOT NULL,
    attribute_id BIGINT NOT NULL,
    attribute_value DOUBLE NOT NULL DEFAULT 0.5,
    confidence DOUBLE NOT NULL DEFAULT 0.9,
    sample_count INT NOT NULL DEFAULT 1,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_cand_attr UNIQUE (candidate_id, attribute_id),
    CONSTRAINT fk_ca_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE,
    CONSTRAINT fk_ca_attribute FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE
);

CREATE INDEX idx_ca_candidate ON candidate_attributes(candidate_id);
CREATE INDEX idx_ca_attribute ON candidate_attributes(attribute_id);

-- 6. QUESTIONS TABLE
CREATE TABLE questions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    attribute_id BIGINT NOT NULL,
    question_text VARCHAR(400) NOT NULL,
    category_id BIGINT NULL,
    priority_weight DOUBLE NOT NULL DEFAULT 1.0,
    times_asked BIGINT NOT NULL DEFAULT 0,
    active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT uk_questions_attribute UNIQUE (attribute_id),
    CONSTRAINT fk_questions_attribute FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE,
    CONSTRAINT fk_questions_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL
);

CREATE INDEX idx_questions_active ON questions(active);

-- 7. GAME_SESSIONS TABLE
CREATE TABLE game_sessions (
    id VARCHAR(36) PRIMARY KEY,
    user_id BIGINT NULL,
    category_id BIGINT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'IN_PROGRESS',
    question_count INT NOT NULL DEFAULT 0,
    top_candidate_id BIGINT NULL,
    top_confidence DOUBLE NOT NULL DEFAULT 0.0,
    reject_count INT NOT NULL DEFAULT 0,
    state_json TEXT NULL,
    client_ip VARCHAR(64) NULL,
    expires_at TIMESTAMP NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP,
    CONSTRAINT fk_sessions_user FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE SET NULL,
    CONSTRAINT fk_sessions_category FOREIGN KEY (category_id) REFERENCES categories(id) ON DELETE SET NULL,
    CONSTRAINT fk_sessions_top_candidate FOREIGN KEY (top_candidate_id) REFERENCES candidates(id) ON DELETE SET NULL
);

CREATE INDEX idx_sessions_status ON game_sessions(status);
CREATE INDEX idx_sessions_created ON game_sessions(created_at);
CREATE INDEX idx_sessions_expires ON game_sessions(expires_at);

-- 8. GAME_ANSWERS TABLE
CREATE TABLE game_answers (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(36) NOT NULL,
    question_id BIGINT NOT NULL,
    attribute_id BIGINT NOT NULL,
    answer_type VARCHAR(24) NOT NULL,
    answer_weight DOUBLE NOT NULL,
    step_number INT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT uk_session_attribute UNIQUE (session_id, attribute_id),
    CONSTRAINT fk_answers_session FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_question FOREIGN KEY (question_id) REFERENCES questions(id) ON DELETE CASCADE,
    CONSTRAINT fk_answers_attribute FOREIGN KEY (attribute_id) REFERENCES attributes(id) ON DELETE CASCADE
);

CREATE INDEX idx_answers_session_step ON game_answers(session_id, step_number);

-- 9. GUESSES TABLE
CREATE TABLE guesses (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(36) NOT NULL,
    candidate_id BIGINT NOT NULL,
    confidence DOUBLE NOT NULL,
    question_number INT NOT NULL,
    is_correct BOOLEAN NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    CONSTRAINT fk_guesses_session FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_guesses_candidate FOREIGN KEY (candidate_id) REFERENCES candidates(id) ON DELETE CASCADE
);

CREATE INDEX idx_guesses_session ON guesses(session_id);
CREATE INDEX idx_guesses_candidate ON guesses(candidate_id, is_correct);
CREATE INDEX idx_guesses_confidence ON guesses(confidence);

-- 10. USER_FEEDBACK TABLE
CREATE TABLE user_feedback (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    session_id VARCHAR(36) NOT NULL,
    actual_candidate_id BIGINT NULL,
    submitted_name VARCHAR(150) NULL,
    rating INT NULL,
    comment VARCHAR(1000) NULL,
    attribute_corrections_json TEXT NULL,
    moderation_status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    reviewed_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    CONSTRAINT fk_feedback_session FOREIGN KEY (session_id) REFERENCES game_sessions(id) ON DELETE CASCADE,
    CONSTRAINT fk_feedback_candidate FOREIGN KEY (actual_candidate_id) REFERENCES candidates(id) ON DELETE SET NULL,
    CONSTRAINT fk_feedback_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_feedback_status ON user_feedback(moderation_status);

-- 11. CANDIDATE_SUBMISSIONS TABLE
CREATE TABLE candidate_submissions (
    id BIGINT AUTO_INCREMENT PRIMARY KEY,
    submitted_by_session_id VARCHAR(36) NULL,
    name VARCHAR(150) NOT NULL,
    category_id BIGINT NOT NULL,
    description VARCHAR(1000) NOT NULL,
    image_url VARCHAR(500) NULL,
    proposed_attributes_json TEXT NULL,
    status VARCHAR(24) NOT NULL DEFAULT 'PENDING',
    admin_notes VARCHAR(500) NULL,
    reviewed_by BIGINT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    reviewed_at TIMESTAMP NULL,
    CONSTRAINT fk_submissions_session FOREIGN KEY (submitted_by_session_id) REFERENCES game_sessions(id) ON DELETE SET NULL,
    CONSTRAINT fk_submissions_category FOREIGN KEY (category_id) REFERENCES categories(id),
    CONSTRAINT fk_submissions_reviewer FOREIGN KEY (reviewed_by) REFERENCES users(id) ON DELETE SET NULL
);

CREATE INDEX idx_submissions_status ON candidate_submissions(status);
CREATE INDEX idx_submissions_name ON candidate_submissions(name);
