UPDATE products SET
    description = 'Полный день игры без ограничения ходов.',
    turns_granted = 0
WHERE code = 'SUB_DAY';

UPDATE products SET
    description = '30 дней игры без ограничения ходов.',
    turns_granted = 0
WHERE code = 'SUB_MONTH';

UPDATE products SET
    description = '365 дней игры без ограничения ходов.',
    turns_granted = 0
WHERE code = 'SUB_YEAR';

UPDATE products SET
    description = '40 ходов. Можно купить без подписки.',
    price_rub = 99,
    turns_granted = 40
WHERE code = 'TURNS_PACK';

UPDATE products SET
    description = '120 ходов. Можно купить без подписки.',
    price_rub = 249,
    turns_granted = 120
WHERE code = 'TURNS_PACK_120';
