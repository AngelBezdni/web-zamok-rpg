ALTER TABLE card_catalog
    ADD COLUMN class_code VARCHAR(16) NOT NULL DEFAULT 'WARRIOR';

UPDATE card_catalog SET class_code = 'TANK' WHERE code IN ('bazaltovyy-strazh', 'kostyanoy-ratnik', 'kapitan-stroya');
UPDATE card_catalog SET class_code = 'HEALER' WHERE code IN ('sestra-lazareta', 'nochnoy-tsiryulnik', 'khranitelnitsa-imen', 'koroleva-rosy', 'zhritsa-polnoluniya');
UPDATE card_catalog SET class_code = 'ARCHER' WHERE code IN ('tihaya-strela', 'seryy-sledopyt');
UPDATE card_catalog SET class_code = 'MAGE' WHERE code IN ('tkach-tumanov', 'iskra-moroka', 'vestnik-rassveta');
UPDATE card_catalog SET class_code = 'ASSASSIN' WHERE code IN ('ten-fonarya', 'alaya-grafinya', 'lisa-semi-khvostov');
UPDATE card_catalog SET class_code = 'SUMMONER' WHERE code IN ('nekromant-prakha');
UPDATE card_catalog SET class_code = 'WARRIOR' WHERE code IN ('knyaz-ugley', 'pepelnyy-vivern', 'velikiy-kagan');
