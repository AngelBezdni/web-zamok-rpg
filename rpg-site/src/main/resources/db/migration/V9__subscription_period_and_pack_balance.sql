ALTER TABLE subscriptions ADD COLUMN purchased_at TIMESTAMPTZ;

UPDATE subscriptions
SET purchased_at = COALESCE(starts_at, updated_at)
WHERE purchased_at IS NULL;

ALTER TABLE payment_orders ADD COLUMN subscription_starts_at TIMESTAMPTZ;
ALTER TABLE payment_orders ADD COLUMN subscription_expires_at TIMESTAMPTZ;
ALTER TABLE payment_orders ADD COLUMN turns_added INTEGER;
ALTER TABLE payment_orders ADD COLUMN turns_balance_after INTEGER;
