DELETE FROM starter_drafts;

DELETE FROM card_rewards WHERE player_card_id IS NULL AND chosen_slot IS NULL;
UPDATE card_rewards SET player_card_id = NULL;

DELETE FROM player_deck_cards;
DELETE FROM player_decks;
DELETE FROM player_cards;

DELETE FROM player_deck_spells;
DELETE FROM player_spells;
