CREATE TABLE app_access_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX app_access_tokens_user_idx ON app_access_tokens (user_id);

CREATE TABLE app_refresh_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ  NOT NULL,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX app_refresh_tokens_user_idx ON app_refresh_tokens (user_id);

CREATE TABLE app_pending_registrations (
    ticket              VARCHAR(64)  PRIMARY KEY,
    username            VARCHAR(32)  NOT NULL,
    password_hash       VARCHAR(100) NOT NULL,
    email               VARCHAR(255) NOT NULL,
    telegram_username   VARCHAR(64),
    code_hash           VARCHAR(64)  NOT NULL,
    expires_at          TIMESTAMPTZ  NOT NULL,
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);
