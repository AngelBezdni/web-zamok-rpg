ALTER TABLE player_cards
    ADD COLUMN hero_blade_rank INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN hero_ward_rank INTEGER NOT NULL DEFAULT 0,
    ADD COLUMN hero_will_rank INTEGER NOT NULL DEFAULT 0;

UPDATE player_cards pc
SET hero_blade_rank = ph.blade_rank,
    hero_ward_rank = ph.ward_rank,
    hero_will_rank = ph.will_rank
FROM player_heroes ph
JOIN player_deck_cards dc
  ON dc.user_id = ph.user_id
 AND dc.slot = 0
WHERE pc.user_id = ph.user_id
  AND pc.id = dc.player_card_id;
