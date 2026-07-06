-- Creates the tables backing the JPA entities designed in Phase 3 (domain model) and
-- extended in Phase 4 (pull_request, repository_metrics, repository GitHub metadata).
-- Ordered by foreign-key dependency. UUID primary keys default to gen_random_uuid()
-- as a safety net for any direct SQL inserts outside Hibernate.

CREATE TABLE app_user (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    email VARCHAR(255) NOT NULL UNIQUE,
    username VARCHAR(255) NOT NULL UNIQUE,
    display_name VARCHAR(255),
    avatar_url VARCHAR(255),
    password_hash VARCHAR(255),
    active BOOLEAN NOT NULL
);

CREATE TABLE github_account (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL UNIQUE REFERENCES app_user (id),
    github_id BIGINT NOT NULL UNIQUE,
    github_username VARCHAR(255) NOT NULL,
    avatar_url VARCHAR(255),
    profile_url VARCHAR(255),
    access_token_encrypted TEXT,
    connected_at TIMESTAMPTZ
);

CREATE TABLE organization (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    login VARCHAR(255) UNIQUE,
    avatar_url VARCHAR(255),
    url VARCHAR(255),
    description TEXT
);

CREATE TABLE source (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    type VARCHAR(255) NOT NULL,
    base_url VARCHAR(255),
    api_base_url VARCHAR(255),
    active BOOLEAN NOT NULL,
    last_synced_at TIMESTAMPTZ
);

CREATE TABLE language (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    color_hex VARCHAR(255)
);

CREATE TABLE label (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    color VARCHAR(255),
    description VARCHAR(255)
);

CREATE TABLE company (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    name VARCHAR(255) NOT NULL UNIQUE,
    website VARCHAR(255),
    logo_url VARCHAR(255),
    description TEXT
);

CREATE TABLE repository (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    organization_id UUID REFERENCES organization (id),
    source_id UUID NOT NULL REFERENCES source (id),
    language_id UUID REFERENCES language (id),
    name VARCHAR(255) NOT NULL,
    full_name VARCHAR(255) NOT NULL UNIQUE,
    url VARCHAR(255),
    description TEXT,
    stars INTEGER NOT NULL,
    forks INTEGER NOT NULL,
    github_repo_id BIGINT UNIQUE,
    default_branch VARCHAR(255),
    archived BOOLEAN NOT NULL,
    visibility VARCHAR(255),
    license_key VARCHAR(255),
    license_name VARCHAR(255),
    open_issues_count INTEGER NOT NULL,
    watchers_count INTEGER NOT NULL,
    subscribers_count INTEGER NOT NULL,
    etag VARCHAR(255),
    last_scanned_at TIMESTAMPTZ
);

CREATE INDEX idx_repository_organization_id ON repository (organization_id);
CREATE INDEX idx_repository_source_id ON repository (source_id);

CREATE TABLE repository_topic (
    repository_id UUID NOT NULL REFERENCES repository (id),
    topic VARCHAR(255)
);

CREATE INDEX idx_repository_topic_repository_id ON repository_topic (repository_id);

CREATE TABLE issue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    repository_id UUID NOT NULL REFERENCES repository (id),
    number INTEGER NOT NULL,
    title VARCHAR(255) NOT NULL,
    body TEXT,
    url VARCHAR(255),
    html_url VARCHAR(255),
    status VARCHAR(255) NOT NULL,
    difficulty VARCHAR(255),
    github_issue_id BIGINT UNIQUE,
    closed_at TIMESTAMPTZ
);

CREATE INDEX idx_issue_repository_id ON issue (repository_id);
CREATE INDEX idx_issue_status ON issue (status);

CREATE TABLE issue_label (
    issue_id UUID NOT NULL REFERENCES issue (id),
    label_id UUID NOT NULL REFERENCES label (id),
    PRIMARY KEY (issue_id, label_id)
);

CREATE TABLE bounty (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    issue_id UUID UNIQUE REFERENCES issue (id),
    source_id UUID NOT NULL REFERENCES source (id),
    amount NUMERIC(12, 2) NOT NULL,
    currency VARCHAR(255) NOT NULL,
    status VARCHAR(255) NOT NULL,
    url VARCHAR(255),
    claimed_by_user_id UUID REFERENCES app_user (id),
    posted_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ
);

CREATE INDEX idx_bounty_status ON bounty (status);

CREATE TABLE job_opportunity (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    company_id UUID NOT NULL REFERENCES company (id),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    url VARCHAR(255),
    location VARCHAR(255),
    remote BOOLEAN NOT NULL,
    employment_type VARCHAR(255),
    posted_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ
);

CREATE TABLE opportunity (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    type VARCHAR(255) NOT NULL,
    source_id UUID NOT NULL REFERENCES source (id),
    repository_id UUID REFERENCES repository (id),
    issue_id UUID UNIQUE REFERENCES issue (id),
    bounty_id UUID UNIQUE REFERENCES bounty (id),
    job_opportunity_id UUID UNIQUE REFERENCES job_opportunity (id),
    title VARCHAR(255) NOT NULL,
    description TEXT,
    url VARCHAR(255),
    difficulty VARCHAR(255),
    published_at TIMESTAMPTZ,
    expires_at TIMESTAMPTZ
);

CREATE INDEX idx_opportunity_type ON opportunity (type);
CREATE INDEX idx_opportunity_source_id ON opportunity (source_id);

CREATE TABLE opportunity_score (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    opportunity_id UUID NOT NULL UNIQUE REFERENCES opportunity (id),
    overall_score DOUBLE PRECISION NOT NULL,
    difficulty_score DOUBLE PRECISION,
    relevance_score DOUBLE PRECISION,
    freshness_score DOUBLE PRECISION,
    model_version VARCHAR(255),
    computed_at TIMESTAMPTZ
);

CREATE TABLE notification (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_user (id),
    type VARCHAR(255) NOT NULL,
    title VARCHAR(255) NOT NULL,
    message TEXT,
    read BOOLEAN NOT NULL,
    related_opportunity_id UUID REFERENCES opportunity (id),
    read_at TIMESTAMPTZ
);

CREATE INDEX idx_notification_user_id ON notification (user_id);

CREATE TABLE watchlist (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_user (id),
    repository_id UUID NOT NULL REFERENCES repository (id),
    UNIQUE (user_id, repository_id)
);

CREATE TABLE saved_issue (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_user (id),
    issue_id UUID NOT NULL REFERENCES issue (id),
    notes VARCHAR(255),
    UNIQUE (user_id, issue_id)
);

CREATE TABLE contribution (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    user_id UUID NOT NULL REFERENCES app_user (id),
    repository_id UUID NOT NULL REFERENCES repository (id),
    issue_id UUID REFERENCES issue (id),
    status VARCHAR(255) NOT NULL,
    submitted_at TIMESTAMPTZ,
    merged_at TIMESTAMPTZ,
    points_awarded INTEGER
);

CREATE INDEX idx_contribution_user_id ON contribution (user_id);

CREATE TABLE pull_request (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    repository_id UUID NOT NULL REFERENCES repository (id),
    number INTEGER NOT NULL,
    title VARCHAR(255) NOT NULL,
    body TEXT,
    state VARCHAR(255) NOT NULL,
    html_url VARCHAR(255),
    author_login VARCHAR(255),
    author_avatar_url VARCHAR(255),
    draft BOOLEAN NOT NULL,
    merged BOOLEAN NOT NULL,
    review_count INTEGER NOT NULL,
    review_status VARCHAR(255),
    has_merge_conflicts BOOLEAN,
    files_changed INTEGER NOT NULL,
    commit_count INTEGER NOT NULL,
    comments INTEGER NOT NULL,
    github_pull_request_id BIGINT UNIQUE,
    merged_at TIMESTAMPTZ,
    closed_at TIMESTAMPTZ
);

CREATE INDEX idx_pull_request_repository_id ON pull_request (repository_id);

CREATE TABLE pull_request_requested_reviewer (
    pull_request_id UUID NOT NULL REFERENCES pull_request (id),
    reviewer_login VARCHAR(255)
);

CREATE TABLE repository_metrics (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    created_at TIMESTAMPTZ NOT NULL,
    updated_at TIMESTAMPTZ NOT NULL,
    repository_id UUID NOT NULL UNIQUE REFERENCES repository (id),
    popularity_score DOUBLE PRECISION,
    community_score DOUBLE PRECISION,
    maintenance_score DOUBLE PRECISION,
    contribution_score DOUBLE PRECISION,
    velocity_score DOUBLE PRECISION,
    beginner_friendliness_score DOUBLE PRECISION,
    health_score DOUBLE PRECISION NOT NULL,
    contributors_count INTEGER NOT NULL,
    releases_count INTEGER NOT NULL,
    latest_commit_at TIMESTAMPTZ,
    computed_at TIMESTAMPTZ NOT NULL,
    model_version VARCHAR(255)
);
