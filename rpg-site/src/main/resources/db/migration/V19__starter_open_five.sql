ALTER TABLE starter_drafts ADD COLUMN opened_ids VARCHAR(80) NOT NULL DEFAULT '';

DELETE FROM starter_drafts;

UPDATE card_rewards SET player_card_id = NULL;
DELETE FROM player_deck_cards;
DELETE FROM player_decks;
DELETE FROM player_cards;
