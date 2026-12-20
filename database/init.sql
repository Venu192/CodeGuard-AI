-- ==============================================================================
-- AI-Powered Code Review Agent - PostgreSQL Schema Initialization
-- ==============================================================================
-- Note: Hibernate ddl-auto=update will also validate/sync this schema on startup.
-- Running this script initializes tables, foreign keys, constraints, and indexes.

CREATE EXTENSION IF NOT EXISTS "pgcrypto";

-- 1. users
CREATE TABLE IF NOT EXISTS users (
    id              BIGSERIAL PRIMARY KEY,
    full_name       VARCHAR(120) NOT NULL,
    email           VARCHAR(180) NOT NULL UNIQUE,
    password_hash   VARCHAR(255) NOT NULL,
    role            VARCHAR(30)  NOT NULL DEFAULT 'USER',
    job_title       VARCHAR(120),
    company         VARCHAR(120),
    avatar_url      VARCHAR(500),
    active          BOOLEAN      NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_users_email ON users(email);

-- 2. github_accounts
CREATE TABLE IF NOT EXISTS github_accounts (
    id                   BIGSERIAL PRIMARY KEY,
    user_id              BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    github_user_id       BIGINT,
    github_username      VARCHAR(120) NOT NULL,
    display_name         VARCHAR(180),
    avatar_url           VARCHAR(500),
    encrypted_token      TEXT         NOT NULL,
    token_iv             VARCHAR(64)  NOT NULL,
    token_last_four      VARCHAR(8),
    webhook_secret_enc   TEXT,
    connected_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_github_accounts_user UNIQUE (user_id)
);

CREATE INDEX IF NOT EXISTS idx_github_accounts_user_id ON github_accounts(user_id);

-- 3. repositories
CREATE TABLE IF NOT EXISTS repositories (
    id                 BIGSERIAL PRIMARY KEY,
    user_id            BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    github_account_id  BIGINT       REFERENCES github_accounts(id) ON DELETE SET NULL,
    github_repo_id     BIGINT       NOT NULL,
    name               VARCHAR(200) NOT NULL,
    full_name          VARCHAR(300) NOT NULL,
    owner_login        VARCHAR(120) NOT NULL,
    description        TEXT,
    html_url           VARCHAR(500) NOT NULL,
    default_branch     VARCHAR(120) NOT NULL DEFAULT 'main',
    primary_language   VARCHAR(80),
    is_private         BOOLEAN      NOT NULL DEFAULT FALSE,
    webhook_enabled    BOOLEAN      NOT NULL DEFAULT FALSE,
    stars_count        INTEGER      NOT NULL DEFAULT 0,
    open_issues_count  INTEGER      NOT NULL DEFAULT 0,
    last_synced_at     TIMESTAMPTZ,
    created_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at         TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_repositories_user_github_repo UNIQUE (user_id, github_repo_id)
);

CREATE INDEX IF NOT EXISTS idx_repositories_user_id ON repositories(user_id);
CREATE INDEX IF NOT EXISTS idx_repositories_full_name ON repositories(full_name);

-- 4. pull_requests
CREATE TABLE IF NOT EXISTS pull_requests (
    id              BIGSERIAL PRIMARY KEY,
    repository_id   BIGINT       NOT NULL REFERENCES repositories(id) ON DELETE CASCADE,
    pr_number       INTEGER      NOT NULL,
    github_pr_id    BIGINT,
    title           VARCHAR(500) NOT NULL,
    body            TEXT,
    state           VARCHAR(30)  NOT NULL DEFAULT 'open',
    author_login    VARCHAR(120),
    author_avatar   VARCHAR(500),
    head_branch     VARCHAR(255),
    head_sha        VARCHAR(64),
    base_branch     VARCHAR(255),
    html_url        VARCHAR(500),
    additions       INTEGER      NOT NULL DEFAULT 0,
    deletions       INTEGER      NOT NULL DEFAULT 0,
    changed_files   INTEGER      NOT NULL DEFAULT 0,
    last_synced_at  TIMESTAMPTZ,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    CONSTRAINT uq_pull_requests_repo_number UNIQUE (repository_id, pr_number)
);

CREATE INDEX IF NOT EXISTS idx_pull_requests_repo_id ON pull_requests(repository_id);
CREATE INDEX IF NOT EXISTS idx_pull_requests_state ON pull_requests(state);

-- 5. code_reviews
CREATE TABLE IF NOT EXISTS code_reviews (
    id                  BIGSERIAL PRIMARY KEY,
    pull_request_id     BIGINT       NOT NULL REFERENCES pull_requests(id) ON DELETE CASCADE,
    user_id             BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    status              VARCHAR(30)  NOT NULL DEFAULT 'PENDING',
    model_used          VARCHAR(100),
    trigger_source      VARCHAR(40)  NOT NULL DEFAULT 'MANUAL',
    demo_mode           BOOLEAN      NOT NULL DEFAULT FALSE,
    overall_summary     TEXT,
    total_issues        INTEGER      NOT NULL DEFAULT 0,
    critical_count      INTEGER      NOT NULL DEFAULT 0,
    high_count          INTEGER      NOT NULL DEFAULT 0,
    medium_count        INTEGER      NOT NULL DEFAULT 0,
    low_count           INTEGER      NOT NULL DEFAULT 0,
    files_analyzed      INTEGER      NOT NULL DEFAULT 0,
    duration_ms         BIGINT,
    published_to_github BOOLEAN      NOT NULL DEFAULT FALSE,
    github_review_id    BIGINT,
    error_message       TEXT,
    started_at          TIMESTAMPTZ,
    completed_at        TIMESTAMPTZ,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_code_reviews_pr_id ON code_reviews(pull_request_id);
CREATE INDEX IF NOT EXISTS idx_code_reviews_user_id ON code_reviews(user_id);
CREATE INDEX IF NOT EXISTS idx_code_reviews_status ON code_reviews(status);
CREATE INDEX IF NOT EXISTS idx_code_reviews_created_at ON code_reviews(created_at DESC);

-- 6. review_issues
CREATE TABLE IF NOT EXISTS review_issues (
    id                   BIGSERIAL PRIMARY KEY,
    code_review_id       BIGINT       NOT NULL REFERENCES code_reviews(id) ON DELETE CASCADE,
    file_name            VARCHAR(500) NOT NULL,
    line_number          INTEGER,
    line_verified        BOOLEAN      NOT NULL DEFAULT FALSE,
    title                VARCHAR(300) NOT NULL,
    description          TEXT         NOT NULL,
    severity             VARCHAR(20)  NOT NULL,
    category             VARCHAR(50)  NOT NULL,
    why_problem          TEXT         NOT NULL,
    recommended_solution TEXT         NOT NULL,
    original_code        TEXT,
    suggested_code       TEXT,
    source_engine        VARCHAR(40)  NOT NULL DEFAULT 'AI_LLM',
    evidence             TEXT,
    published_comment_id BIGINT,
    created_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at           TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_review_issues_review_id ON review_issues(code_review_id);
CREATE INDEX IF NOT EXISTS idx_review_issues_severity ON review_issues(severity);
CREATE INDEX IF NOT EXISTS idx_review_issues_file_name ON review_issues(file_name);

-- 7. review_history
CREATE TABLE IF NOT EXISTS review_history (
    id              BIGSERIAL PRIMARY KEY,
    code_review_id  BIGINT       REFERENCES code_reviews(id) ON DELETE SET NULL,
    user_id         BIGINT       NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    repository_name VARCHAR(300) NOT NULL,
    pr_number       INTEGER      NOT NULL,
    pr_title        VARCHAR(500),
    action          VARCHAR(60)  NOT NULL,
    status          VARCHAR(30)  NOT NULL,
    total_issues    INTEGER      NOT NULL DEFAULT 0,
    details         TEXT,
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX IF NOT EXISTS idx_review_history_user_id ON review_history(user_id);
CREATE INDEX IF NOT EXISTS idx_review_history_created_at ON review_history(created_at DESC);
