-- Unified initial schema migration
CREATE TABLE IF NOT EXISTS users (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    username VARCHAR(255) NOT NULL UNIQUE,
    name VARCHAR(255),
    is_guest BOOLEAN NOT NULL DEFAULT FALSE,
    password_hash TEXT,
    created_by VARCHAR(36),
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    modified_by VARCHAR(36),
    modified_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_users_username ON users(username);

CREATE TABLE IF NOT EXISTS user_fcm_tokens (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    token TEXT NOT NULL UNIQUE,
    platform VARCHAR(32) NOT NULL DEFAULT 'android',
    is_active BOOLEAN NOT NULL DEFAULT TRUE,
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    last_seen_at TIMESTAMPTZ NOT NULL DEFAULT now()
);

CREATE INDEX IF NOT EXISTS idx_user_fcm_tokens_user_id_active
ON user_fcm_tokens(user_id, is_active);

CREATE TABLE IF NOT EXISTS applications (
    id VARCHAR(36) PRIMARY KEY DEFAULT gen_random_uuid()::text,
    owner_user_id VARCHAR(36) NOT NULL REFERENCES users(id) ON DELETE CASCADE,
    app_type VARCHAR(32) NOT NULL,
    status VARCHAR(32) NOT NULL DEFAULT 'SUBMITTED',
    created_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT now(),
    payload JSONB NOT NULL,
    source_meta JSONB,
    CONSTRAINT chk_applications_type CHECK (
        app_type IN ('CONSUMER_CREDIT', 'CREDIT_CARD', 'MORTGAGE', 'AUTO_LOAN')
    ),
    CONSTRAINT chk_applications_status CHECK (
        status IN ('SUBMITTED', 'IMPORTED', 'APPROVED')
    )
);

CREATE INDEX IF NOT EXISTS idx_applications_owner_created_at
ON applications(owner_user_id, created_at DESC);

CREATE INDEX IF NOT EXISTS idx_applications_status
ON applications(status);
