ALTER TABLE card_race_matchups
    ADD COLUMN dice_bonus INT NOT NULL DEFAULT 0;

UPDATE card_race_matchups
SET multiplier = 1.00,
    dice_bonus = 0;

UPDATE card_race_matchups
SET dice_bonus = 2
WHERE (attacker_code, defender_code) IN (
    ('VAMPIRE', 'HUMAN'),
    ('HUMAN', 'WEREWOLF'),
    ('WEREWOLF', 'VAMPIRE'),
    ('DEMON', 'UNDEAD'),
    ('UNDEAD', 'ELF'),
    ('ELF', 'DEMON'),
    ('ORC', 'FAIRY'),
    ('FAIRY', 'GOLEM'),
    ('GOLEM', 'ORC'),
    ('DRAGON', 'KITSUNE'),
    ('KITSUNE', 'ANGEL'),
    ('ANGEL', 'DRAGON')
);

UPDATE card_races SET strength_note = 'сильнее людей: +2 к броску атаки', weakness_note = 'оборотни получают +2 к броску против вампиров' WHERE code = 'VAMPIRE';
UPDATE card_races SET strength_note = 'сильнее нежити: +2 к броску атаки', weakness_note = 'эльфы получают +2 к броску против демонов' WHERE code = 'DEMON';
UPDATE card_races SET strength_note = 'сильнее вампиров: +2 к броску атаки', weakness_note = 'люди получают +2 к броску против оборотней' WHERE code = 'WEREWOLF';
UPDATE card_races SET strength_note = 'сильнее фей: +2 к броску атаки', weakness_note = 'големы получают +2 к броску против орков' WHERE code = 'ORC';
UPDATE card_races SET strength_note = 'сильнее оборотней: +2 к броску атаки', weakness_note = 'вампиры получают +2 к броску против людей' WHERE code = 'HUMAN';
UPDATE card_races SET strength_note = 'сильнее демонов: +2 к броску атаки', weakness_note = 'нежить получает +2 к броску против эльфов' WHERE code = 'ELF';
UPDATE card_races SET strength_note = 'сильнее эльфов: +2 к броску атаки', weakness_note = 'демоны получают +2 к броску против нежити' WHERE code = 'UNDEAD';
UPDATE card_races SET strength_note = 'сильнее драконидов: +2 к броску атаки', weakness_note = 'кицунэ получают +2 к броску против ангелов' WHERE code = 'ANGEL';
UPDATE card_races SET strength_note = 'сильнее кицунэ: +2 к броску атаки', weakness_note = 'ангелы получают +2 к броску против драконидов' WHERE code = 'DRAGON';
UPDATE card_races SET strength_note = 'сильнее големов: +2 к броску атаки', weakness_note = 'орки получают +2 к броску против фей' WHERE code = 'FAIRY';
UPDATE card_races SET strength_note = 'сильнее ангелов: +2 к броску атаки', weakness_note = 'дракониды получают +2 к броску против кицунэ' WHERE code = 'KITSUNE';
UPDATE card_races SET strength_note = 'сильнее орков: +2 к броску атаки', weakness_note = 'феи получают +2 к броску против големов' WHERE code = 'GOLEM';
