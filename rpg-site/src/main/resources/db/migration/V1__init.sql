CREATE TABLE users (
    id              BIGSERIAL PRIMARY KEY,
    username        VARCHAR(32)  NOT NULL,
    password_hash   VARCHAR(100) NOT NULL,
    email           VARCHAR(255),
    email_verified  BOOLEAN      NOT NULL DEFAULT FALSE,
    telegram_id     BIGINT,
    telegram_username VARCHAR(64),
    created_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE UNIQUE INDEX users_username_lower_uidx ON users (LOWER(username));
CREATE UNIQUE INDEX users_email_lower_uidx ON users (LOWER(email)) WHERE email IS NOT NULL;
CREATE UNIQUE INDEX users_telegram_id_uidx ON users (telegram_id) WHERE telegram_id IS NOT NULL;

CREATE TABLE email_verification_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64)  NOT NULL UNIQUE,
    new_email   VARCHAR(255) NOT NULL,
    expires_at  TIMESTAMPTZ  NOT NULL,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE TABLE password_reset_tokens (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    token_hash  VARCHAR(64) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE telegram_bind_codes (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT      NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    code        VARCHAR(12) NOT NULL UNIQUE,
    expires_at  TIMESTAMPTZ NOT NULL,
    used_at     TIMESTAMPTZ,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE products (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(32)  NOT NULL UNIQUE,
    title           VARCHAR(80)  NOT NULL,
    description     VARCHAR(255) NOT NULL,
    price_stars     INTEGER      NOT NULL,
    active          BOOLEAN      NOT NULL DEFAULT TRUE
);

CREATE TABLE payment_orders (
    id                  BIGSERIAL PRIMARY KEY,
    public_id           VARCHAR(36)  NOT NULL UNIQUE,
    user_id             BIGINT       NOT NULL REFERENCES users (id),
    product_id          BIGINT       NOT NULL REFERENCES products (id),
    amount_stars        INTEGER      NOT NULL,
    status              VARCHAR(16)  NOT NULL,
    telegram_payment_id VARCHAR(128),
    created_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW(),
    paid_at             TIMESTAMPTZ,
    updated_at          TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX payment_orders_user_created_idx ON payment_orders (user_id, created_at DESC);

INSERT INTO products (code, title, description, price_stars) VALUES
    ('TURNS_PACK', 'Пакет ходов', 'Дополнительные сообщения и сцены сверх суточного лимита.', 50),
    ('PREMIUM_30', 'Премиум на 30 дней', 'Больше ходов, длинная память кампании и слот второй кампании.', 250),
    ('ADVENTURE_MODULE', 'Модуль приключения', 'Готовый сюжет на несколько вечеров, отдельно от основной кампании.', 120);
