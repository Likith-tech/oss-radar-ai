-- Phase 5: user skill profiles driving the recommendation engine's languageMatch and
-- difficultyMatch scoring factors.

CREATE TABLE user_skill_profile (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL UNIQUE REFERENCES app_user (id),
    difficulty_preference VARCHAR(255)
);

CREATE TABLE user_skill_profile_language (
    user_skill_profile_id UUID NOT NULL REFERENCES user_skill_profile (id),
    language_id UUID NOT NULL REFERENCES language (id),
    PRIMARY KEY (user_skill_profile_id, language_id)
);

CREATE TABLE user_skill_profile_interest_tag (
    user_skill_profile_id UUID NOT NULL REFERENCES user_skill_profile (id),
    interest_tag VARCHAR(255)
);

CREATE INDEX idx_user_skill_profile_interest_tag_profile_id
    ON user_skill_profile_interest_tag (user_skill_profile_id);
