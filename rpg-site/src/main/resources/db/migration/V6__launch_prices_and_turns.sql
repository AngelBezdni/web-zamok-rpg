ALTER TABLE products ADD COLUMN turns_granted INTEGER NOT NULL DEFAULT 0;
ALTER TABLE products ADD COLUMN sort_order INTEGER NOT NULL DEFAULT 100;

UPDATE products SET
    title = 'День',
    description = 'Доступ к кампании на 1 день и 40 ходов.',
    price_rub = 79,
    turns_granted = 40,
    sort_order = 10
WHERE code = 'SUB_DAY';

UPDATE products SET
    title = 'Месяц',
    description = 'Доступ к кампании на 30 дней и 360 ходов.',
    price_rub = 349,
    turns_granted = 360,
    sort_order = 20
WHERE code = 'SUB_MONTH';

UPDATE products SET
    title = 'Год',
    description = 'Доступ к кампании на 365 дней и 4320 ходов.',
    price_rub = 2990,
    turns_granted = 4320,
    sort_order = 30
WHERE code = 'SUB_YEAR';

UPDATE products SET
    title = 'Пакет 40 ходов',
    description = '40 дополнительных ходов сверх лимита подписки.',
    price_rub = 69,
    duration_days = 0,
    subscription = FALSE,
    active = TRUE,
    turns_granted = 40,
    sort_order = 40
WHERE code = 'TURNS_PACK';

INSERT INTO products (code, title, description, price_stars, price_rub, duration_days, subscription, active, turns_granted, sort_order)
VALUES (
    'TURNS_PACK_120',
    'Пакет 120 ходов',
    '120 дополнительных ходов сверх лимита подписки.',
    0,
    169,
    0,
    FALSE,
    TRUE,
    120,
    50
);

ALTER TABLE users ADD COLUMN turns_balance INTEGER NOT NULL DEFAULT 0;

UPDATE users u
SET turns_balance = 360
FROM subscriptions s
WHERE s.user_id = u.id
  AND s.status = 'ACTIVE'
  AND s.expires_at > NOW()
  AND u.turns_balance = 0;
