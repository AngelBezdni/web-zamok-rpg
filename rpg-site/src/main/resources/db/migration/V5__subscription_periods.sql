UPDATE products
SET active = FALSE
WHERE code IN ('TURNS_PACK', 'ADVENTURE_MODULE', 'PREMIUM_30');

INSERT INTO products (code, title, description, price_stars, price_rub, duration_days, subscription, active)
VALUES
    ('SUB_DAY', 'День', 'Доступ к кампании на 1 день.', 0, 99, 1, TRUE, TRUE),
    ('SUB_MONTH', 'Месяц', 'Доступ к кампании на 30 дней.', 0, 499, 30, TRUE, TRUE),
    ('SUB_YEAR', 'Год', 'Доступ к кампании на 365 дней.', 0, 3990, 365, TRUE, TRUE);
