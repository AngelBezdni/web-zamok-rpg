UPDATE card_catalog
SET durability = durability * 3,
    updated_at = NOW()
WHERE active = TRUE;

ALTER TABLE player_cards
    ADD COLUMN experience INTEGER NOT NULL DEFAULT 0;
