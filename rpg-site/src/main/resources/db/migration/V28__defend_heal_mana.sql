UPDATE card_skills
SET mana_cost = CASE
    WHEN power >= 8 THEN 5
    WHEN power >= 5 THEN 4
    ELSE 3
END
WHERE skill_type = 'HEAL' OR effect_kind = 'HEAL';

UPDATE spell_catalog
SET mana_cost = CASE
    WHEN power >= 8 THEN 5
    WHEN power >= 5 THEN 4
    ELSE 3
END
WHERE spell_type = 'HEAL';
