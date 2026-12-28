ALTER TABLE card_skills ADD COLUMN mana_cost INTEGER NOT NULL DEFAULT 2;
ALTER TABLE card_skills ADD COLUMN effect_kind VARCHAR(16) NOT NULL DEFAULT 'ATTACK';

UPDATE card_skills SET mana_cost = CASE slot
    WHEN 1 THEN 2
    WHEN 2 THEN 2
    WHEN 3 THEN 3
    WHEN 4 THEN 4
    WHEN 5 THEN 5
    ELSE 2
END;

UPDATE card_skills SET effect_kind = CASE
    WHEN skill_type = 'HEAL' THEN 'HEAL'
    WHEN skill_type = 'CURSE' AND slot = 5 THEN 'DOT'
    WHEN skill_type = 'CURSE' THEN 'WEAKEN'
    ELSE 'ATTACK'
END;

ALTER TABLE spell_catalog ADD COLUMN drop_enabled BOOLEAN NOT NULL DEFAULT TRUE;
ALTER TABLE spell_catalog ADD COLUMN image_file VARCHAR(120);

CREATE TABLE starter_drafts (
    user_id      BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    catalog_ids  VARCHAR(400) NOT NULL
);

UPDATE card_rewards SET player_card_id = NULL;
DELETE FROM player_deck_cards;
DELETE FROM player_decks;
DELETE FROM player_cards;
