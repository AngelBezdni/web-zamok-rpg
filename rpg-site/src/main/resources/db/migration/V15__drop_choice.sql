ALTER TABLE card_rewards ALTER COLUMN catalog_id DROP NOT NULL;
ALTER TABLE card_rewards ALTER COLUMN player_card_id DROP NOT NULL;
ALTER TABLE card_rewards ADD COLUMN offer_catalog_ids VARCHAR(80);
ALTER TABLE card_rewards ADD COLUMN chosen_slot INTEGER;
