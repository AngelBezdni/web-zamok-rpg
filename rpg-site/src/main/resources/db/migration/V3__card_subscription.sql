ALTER TABLE products ADD COLUMN price_rub INTEGER;
ALTER TABLE products ADD COLUMN duration_days INTEGER NOT NULL DEFAULT 0;
ALTER TABLE products ADD COLUMN subscription BOOLEAN NOT NULL DEFAULT FALSE;

UPDATE products SET price_rub = 99, duration_days = 0, subscription = FALSE WHERE code = 'TURNS_PACK';
UPDATE products SET price_rub = 499, duration_days = 30, subscription = TRUE WHERE code = 'PREMIUM_30';
UPDATE products SET price_rub = 299, duration_days = 0, subscription = FALSE WHERE code = 'ADVENTURE_MODULE';

ALTER TABLE products ALTER COLUMN price_rub SET NOT NULL;
ALTER TABLE products ALTER COLUMN price_stars DROP NOT NULL;

ALTER TABLE payment_orders ADD COLUMN amount_rub INTEGER;
ALTER TABLE payment_orders ADD COLUMN provider VARCHAR(32);
ALTER TABLE payment_orders ADD COLUMN provider_payment_id VARCHAR(128);
ALTER TABLE payment_orders ADD COLUMN payment_url VARCHAR(512);
ALTER TABLE payment_orders ADD COLUMN card_last4 VARCHAR(4);

UPDATE payment_orders SET amount_rub = COALESCE(amount_stars, 0) WHERE amount_rub IS NULL;
ALTER TABLE payment_orders ALTER COLUMN amount_rub SET NOT NULL;
ALTER TABLE payment_orders ALTER COLUMN amount_stars DROP NOT NULL;

CREATE UNIQUE INDEX payment_orders_provider_payment_uidx
    ON payment_orders (provider_payment_id)
    WHERE provider_payment_id IS NOT NULL;

CREATE TABLE subscriptions (
    id          BIGSERIAL PRIMARY KEY,
    user_id     BIGINT       NOT NULL UNIQUE REFERENCES users (id),
    status      VARCHAR(16)  NOT NULL,
    starts_at   TIMESTAMPTZ,
    expires_at  TIMESTAMPTZ,
    updated_at  TIMESTAMPTZ  NOT NULL DEFAULT NOW()
);

CREATE INDEX subscriptions_expires_idx ON subscriptions (expires_at);
