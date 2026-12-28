-- 20 героев набора «Этот жестокий мир». Остальные карты каталога выключены.
UPDATE card_catalog SET active = FALSE, drop_enabled = FALSE, updated_at = NOW()
WHERE code NOT IN ('alaya-grafinya', 'nochnoy-tsiryulnik', 'knyaz-ugley', 'seryy-sledopyt', 'zhritsa-polnoluniya', 'velikiy-kagan', 'kapitan-stroya', 'sestra-lazareta', 'tihaya-strela', 'tkach-tumanov', 'kostyanoy-ratnik', 'nekromant-prakha', 'vestnik-rassveta', 'khranitelnitsa-imen', 'pepelnyy-vivern', 'iskra-moroka', 'koroleva-rosy', 'lisa-semi-khvostov', 'ten-fonarya', 'bazaltovyy-strazh');

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('alaya-grafinya', 'VAMPIRE', 'Алая графиня', 'Графиня ночного двора. Держит ближний бой на крови и добивает уже раненую цель.', 'EPIC', 7, 8, 9, 15, TRUE, 'vampire-alaya-grafinya.png', 'Anime fantasy character card portrait, race VAMPIRE, hero Алая графиня, crimson countess in a night court, duel pose, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'alaya-grafinya');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Укус двора', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 16–18. Против уязвимой расы 20–22, против стойкой 12–14.' FROM card_catalog WHERE code = 'alaya-grafinya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Алая вуаль', 'HEAL', 4, 0, 2, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'alaya-grafinya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Кровавая метка', 'ATTACK', 2, 0, 3, 'ATTACK', 'Урон 15–17. Против уязвимой 19–21, против стойкой 11–13.' FROM card_catalog WHERE code = 'alaya-grafinya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Пир графини', 'ATTACK', 5, 0, 4, 'ATTACK', 'Урон 18–20. Против уязвимой 23–25, против стойкой 14–16.' FROM card_catalog WHERE code = 'alaya-grafinya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Печать бала', 'CURSE', 3, 3, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'alaya-grafinya';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('nochnoy-tsiryulnik', 'VAMPIRE', 'Ночной цирюльник', 'Цирюльник вампирского двора. Режет редко и возвращает стойкость своим за счёт чужой крови.', 'SELECT', 5, 8, 6, 16, TRUE, 'vampire-nochnoy-tsiryulnik.png', 'Anime fantasy character card portrait, race VAMPIRE, hero Ночной цирюльник, pale night barber with silver razors, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'nochnoy-tsiryulnik');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Надрез', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 8–10.' FROM card_catalog WHERE code = 'nochnoy-tsiryulnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Переливание', 'HEAL', 5, 0, 3, 'HEAL', 'Лечит союзнику 5 стойкости.' FROM card_catalog WHERE code = 'nochnoy-tsiryulnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Сонная жила', 'CURSE', 2, 2, 3, 'WEAKEN', 'Удар цели слабее на 2 в течение 2 ходов.' FROM card_catalog WHERE code = 'nochnoy-tsiryulnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Кровопускание', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 12–14. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'nochnoy-tsiryulnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Чума жил', 'CURSE', 2, 3, 4, 'DOT', 'Цель теряет 2 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'nochnoy-tsiryulnik';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('knyaz-ugley', 'DEMON', 'Князь углей', 'Князь пепельного трона. Бьёт тяжело и оставляет на цели жар, который трудно сбить.', 'LEGENDARY', 8, 5, 10, 16, TRUE, 'demon-knyaz-ugley.png', 'Anime fantasy character card portrait, race DEMON, hero Князь углей, demon prince of coals and ash crown, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'knyaz-ugley');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Удар углей', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 16–18. Против уязвимой 21–23, против стойкой 13–15.' FROM card_catalog WHERE code = 'knyaz-ugley';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Пепельный плевок', 'ATTACK', 2, 0, 3, 'ATTACK', 'Урон 15–17. Против уязвимой 19–21, против стойкой 12–14.' FROM card_catalog WHERE code = 'knyaz-ugley';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Жар преисподней', 'CURSE', 3, 4, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 4 ходов.' FROM card_catalog WHERE code = 'knyaz-ugley';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Клеймо князя', 'ATTACK', 5, 0, 5, 'ATTACK', 'Урон 18–20. Против уязвимой 23–25, против стойкой 14–16.' FROM card_catalog WHERE code = 'knyaz-ugley';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Пепельный тлен', 'CURSE', 4, 4, 5, 'DOT', 'Цель теряет 4 стойкости в начале своего хода, 4 хода.' FROM card_catalog WHERE code = 'knyaz-ugley';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('seryy-sledopyt', 'WEREWOLF', 'Серый следопыт', 'Следопыт серой стаи. Открывает бой коротким рывком и добивает со второго захода.', 'RARE', 7, 5, 8, 14, TRUE, 'werewolf-seryy-sledopyt.png', 'Anime fantasy character card portrait, race WEREWOLF, hero Серый следопыт, gray wolf tracker in torn cloak, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'seryy-sledopyt');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Рывок', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 13–15. Против уязвимой 16–18, против стойкой 10–12.' FROM card_catalog WHERE code = 'seryy-sledopyt';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Рваный след', 'ATTACK', 4, 0, 3, 'ATTACK', 'Урон 15–17. Против уязвимой 19–21, против стойкой 12–14.' FROM card_catalog WHERE code = 'seryy-sledopyt';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Вой стаи', 'CURSE', 2, 2, 2, 'WEAKEN', 'Удар цели слабее на 2 в течение 2 ходов.' FROM card_catalog WHERE code = 'seryy-sledopyt';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Засада', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 14–16. Против уязвимой 18–20, против стойкой 11–13.' FROM card_catalog WHERE code = 'seryy-sledopyt';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Клык луны', 'CURSE', 2, 2, 5, 'DOT', 'Цель теряет 2 стойкости в начале своего хода, 2 хода.' FROM card_catalog WHERE code = 'seryy-sledopyt';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('zhritsa-polnoluniya', 'WEREWOLF', 'Жрица полнолуния', 'Жрица полной луны. Лечит стаю и сбивает ярость врага воем.', 'ELITE', 6, 7, 6, 17, TRUE, 'werewolf-zhritsa-polnoluniya.png', 'Anime fantasy character card portrait, race WEREWOLF, hero Жрица полнолуния, moon priestess with silver fur and ritual staff, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'zhritsa-polnoluniya');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Лунный толчок', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 9–11.' FROM card_catalog WHERE code = 'zhritsa-polnoluniya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Обряд стаи', 'HEAL', 4, 0, 2, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'zhritsa-polnoluniya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Песнь охоты', 'CURSE', 3, 3, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 3 ходов.' FROM card_catalog WHERE code = 'zhritsa-polnoluniya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Коготь жрицы', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'zhritsa-polnoluniya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Полнолунный мор', 'CURSE', 3, 3, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'zhritsa-polnoluniya';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('velikiy-kagan', 'ORC', 'Великий каган', 'Каган орды. Ломает строй силой и заканчивает бой казнью, а не долгим проклятием.', 'ANCIENT', 10, 4, 9, 19, TRUE, 'orc-velikiy-kagan.png', 'Anime fantasy character card portrait, race ORC, hero Великий каган, orc khagan in iron and bone armor, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'velikiy-kagan');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Удар кагана', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 16–18. Против уязвимой 20–22, против стойкой 12–14.' FROM card_catalog WHERE code = 'velikiy-kagan';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Клич орды', 'HEAL', 3, 0, 3, 'HEAL', 'Лечит союзнику 3 стойкости.' FROM card_catalog WHERE code = 'velikiy-kagan';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Ярмо орды', 'CURSE', 4, 4, 4, 'WEAKEN', 'Удар цели слабее на 4 в течение 4 ходов.' FROM card_catalog WHERE code = 'velikiy-kagan';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Сокрушение врат', 'ATTACK', 5, 0, 4, 'ATTACK', 'Урон 18–20. Против уязвимой 23–25, против стойкой 14–16.' FROM card_catalog WHERE code = 'velikiy-kagan';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Казнь кагана', 'ATTACK', 4, 0, 5, 'ATTACK', 'Урон 17–19. Против уязвимой 21–23, против стойкой 13–15.' FROM card_catalog WHERE code = 'velikiy-kagan';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('kapitan-stroya', 'HUMAN', 'Капитан строя', 'Капитан замкового строя. Держит линию, лечит соседа и продавливает прорыв.', 'FINE', 7, 6, 7, 17, TRUE, 'human-kapitan-stroya.png', 'Anime fantasy character card portrait, race HUMAN, hero Капитан строя, castle captain with banner and steel, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'kapitan-stroya');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Удар строя', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 12–14. Против уязвимой 16–18, против стойкой 9–11.' FROM card_catalog WHERE code = 'kapitan-stroya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Перевязка', 'HEAL', 4, 0, 2, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'kapitan-stroya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Приказ стоять', 'CURSE', 2, 2, 3, 'WEAKEN', 'Удар цели слабее на 2 в течение 2 ходов.' FROM card_catalog WHERE code = 'kapitan-stroya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Прорыв линии', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 14–16. Против уязвимой 18–20, против стойкой 11–13.' FROM card_catalog WHERE code = 'kapitan-stroya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Знамя капитана', 'ATTACK', 3, 0, 5, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'kapitan-stroya';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('sestra-lazareta', 'HUMAN', 'Сестра лазарета', 'Сестра полевого лазарета. Почти не ищет урона и держит колоду лечением.', 'RARE', 5, 7, 5, 16, TRUE, 'human-sestra-lazareta.png', 'Anime fantasy character card portrait, race HUMAN, hero Сестра лазарета, field medic sister with satchel and lantern, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'sestra-lazareta');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Посох сестры', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 10–12. Против уязвимой 12–14, против стойкой 7–9.' FROM card_catalog WHERE code = 'sestra-lazareta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Малая перевязка', 'HEAL', 4, 0, 2, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'sestra-lazareta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Успокоительный отвар', 'CURSE', 2, 2, 3, 'WEAKEN', 'Удар цели слабее на 2 в течение 2 ходов.' FROM card_catalog WHERE code = 'sestra-lazareta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Укол ланцета', 'ATTACK', 3, 0, 3, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 8–10.' FROM card_catalog WHERE code = 'sestra-lazareta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Полевой обряд', 'HEAL', 6, 0, 5, 'HEAL', 'Лечит союзнику 6 стойкости.' FROM card_catalog WHERE code = 'sestra-lazareta';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('tihaya-strela', 'ELF', 'Тихая стрела', 'Эльфийская лучница. Бьёт точно и ставит яд листвы вместо грубой силы.', 'FINE', 4, 10, 7, 13, TRUE, 'elf-tihaya-strela.png', 'Anime fantasy character card portrait, race ELF, hero Тихая стрела, silent elf archer among leaves, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'tihaya-strela');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Тихий выстрел', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'tihaya-strela';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Второй выстрел', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 12–14. Против уязвимой 16–18, против стойкой 9–11.' FROM card_catalog WHERE code = 'tihaya-strela';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Опутывание', 'CURSE', 3, 2, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 2 ходов.' FROM card_catalog WHERE code = 'tihaya-strela';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Стрела кроны', 'ATTACK', 5, 0, 4, 'ATTACK', 'Урон 15–17. Против уязвимой 19–21, против стойкой 12–14.' FROM card_catalog WHERE code = 'tihaya-strela';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Яд листвы', 'CURSE', 2, 3, 4, 'DOT', 'Цель теряет 2 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'tihaya-strela';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('tkach-tumanov', 'ELF', 'Ткач туманов', 'Ткач рощевого тумана. Путает удар врага и усыпляет цель долгим тленом.', 'UNIQUE', 5, 10, 6, 15, TRUE, 'elf-tkach-tumanov.png', 'Anime fantasy character card portrait, race ELF, hero Ткач туманов, elf mist weaver with pale veils, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'tkach-tumanov');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Игла тумана', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 12–14. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'tkach-tumanov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Роса кроны', 'HEAL', 5, 0, 3, 'HEAL', 'Лечит союзнику 5 стойкости.' FROM card_catalog WHERE code = 'tkach-tumanov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Пелена', 'CURSE', 4, 3, 3, 'WEAKEN', 'Удар цели слабее на 4 в течение 3 ходов.' FROM card_catalog WHERE code = 'tkach-tumanov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Узел тумана', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 14–16. Против уязвимой 17–19, против стойкой 11–13.' FROM card_catalog WHERE code = 'tkach-tumanov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Сон рощи', 'CURSE', 3, 4, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 4 хода.' FROM card_catalog WHERE code = 'tkach-tumanov';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('kostyanoy-ratnik', 'UNDEAD', 'Костяной ратник', 'Ратник из могильного строя. Держит удар костью и почти не ищет красивого урона.', 'RARE', 6, 4, 6, 20, TRUE, 'undead-kostyanoy-ratnik.png', 'Anime fantasy character card portrait, race UNDEAD, hero Костяной ратник, skeletal soldier with rusted shield, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'kostyanoy-ratnik');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Удар кости', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 9–11.' FROM card_catalog WHERE code = 'kostyanoy-ratnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Сбор праха', 'HEAL', 3, 0, 2, 'HEAL', 'Лечит союзнику 3 стойкости.' FROM card_catalog WHERE code = 'kostyanoy-ratnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Скрежет', 'CURSE', 2, 3, 3, 'WEAKEN', 'Удар цели слабее на 2 в течение 3 ходов.' FROM card_catalog WHERE code = 'kostyanoy-ratnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Щитовой толчок', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 9–11.' FROM card_catalog WHERE code = 'kostyanoy-ratnik';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Костяной таран', 'ATTACK', 2, 0, 5, 'ATTACK', 'Урон 10–12. Против уязвимой 13–15, против стойкой 8–10.' FROM card_catalog WHERE code = 'kostyanoy-ratnik';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('nekromant-prakha', 'UNDEAD', 'Некромант праха', 'Некромант могильного праха. Поднимает стойкость слуг и хоронит врага долгим тленом.', 'MYTHIC', 5, 8, 6, 18, TRUE, 'undead-nekromant-prakha.png', 'Anime fantasy character card portrait, race UNDEAD, hero Некромант праха, ash necromancer with bone staff, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'nekromant-prakha');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Костяной шип', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 8–10.' FROM card_catalog WHERE code = 'nekromant-prakha';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Подъём слуги', 'HEAL', 5, 0, 3, 'HEAL', 'Лечит союзнику 5 стойкости.' FROM card_catalog WHERE code = 'nekromant-prakha';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Саван', 'CURSE', 3, 4, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 4 ходов.' FROM card_catalog WHERE code = 'nekromant-prakha';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Жатва', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'nekromant-prakha';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Прах могил', 'CURSE', 4, 4, 5, 'DOT', 'Цель теряет 4 стойкости в начале своего хода, 4 хода.' FROM card_catalog WHERE code = 'nekromant-prakha';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('vestnik-rassveta', 'ANGEL', 'Вестник рассвета', 'Вестник первого света. Бьёт короткой серией лучей и ослепляет цель.', 'SELECT', 6, 8, 6, 16, TRUE, 'angel-vestnik-rassveta.png', 'Anime fantasy character card portrait, race ANGEL, hero Вестник рассвета, dawn messenger with pale wings and spear of light, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'vestnik-rassveta');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Луч рассвета', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'vestnik-rassveta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Копьё света', 'ATTACK', 3, 0, 3, 'ATTACK', 'Урон 12–14. Против уязвимой 16–18, против стойкой 10–12.' FROM card_catalog WHERE code = 'vestnik-rassveta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Ослепление', 'CURSE', 2, 2, 3, 'WEAKEN', 'Удар цели слабее на 2 в течение 2 ходов.' FROM card_catalog WHERE code = 'vestnik-rassveta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Удар зари', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'vestnik-rassveta';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Печать света', 'CURSE', 3, 3, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'vestnik-rassveta';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('khranitelnitsa-imen', 'ANGEL', 'Хранительница имён', 'Хранительница храмовых имён. Закрывает союзника лечением и запрещает врагу сильный удар.', 'RELIC', 5, 9, 5, 19, TRUE, 'angel-khranitelnitsa-imen.png', 'Anime fantasy character card portrait, race ANGEL, hero Хранительница имён, temple keeper with glowing name-scrolls, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'khranitelnitsa-imen');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Касание храма', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 10–12. Против уязвимой 13–15, против стойкой 8–10.' FROM card_catalog WHERE code = 'khranitelnitsa-imen';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Имя защиты', 'HEAL', 6, 0, 3, 'HEAL', 'Лечит союзнику 6 стойкости.' FROM card_catalog WHERE code = 'khranitelnitsa-imen';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Запрет удара', 'CURSE', 4, 3, 4, 'WEAKEN', 'Удар цели слабее на 4 в течение 3 ходов.' FROM card_catalog WHERE code = 'khranitelnitsa-imen';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Кара имени', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 9–11.' FROM card_catalog WHERE code = 'khranitelnitsa-imen';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Круг хранительницы', 'HEAL', 7, 0, 5, 'HEAL', 'Лечит союзнику 7 стойкости.' FROM card_catalog WHERE code = 'khranitelnitsa-imen';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('pepelnyy-vivern', 'DRAGON', 'Пепельный виверн', 'Виверн пепельного неба. Самый тяжёлый удар набора, дорогой по мане и открытый для ответа.', 'DIVINE', 8, 6, 11, 18, TRUE, 'dragon-pepelnyy-vivern.png', 'Anime fantasy character card portrait, race DRAGON, hero Пепельный виверн, ash wyvern rider with scorched wings, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'pepelnyy-vivern');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Пепельный коготь', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 18–20. Против уязвимой 22–24, против стойкой 14–16.' FROM card_catalog WHERE code = 'pepelnyy-vivern';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Короткое пламя', 'ATTACK', 2, 0, 3, 'ATTACK', 'Урон 17–19. Против уязвимой 21–23, против стойкой 13–15.' FROM card_catalog WHERE code = 'pepelnyy-vivern';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Жар чешуи', 'CURSE', 3, 3, 4, 'WEAKEN', 'Удар цели слабее на 3 в течение 3 ходов.' FROM card_catalog WHERE code = 'pepelnyy-vivern';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Пикирование', 'ATTACK', 5, 0, 5, 'ATTACK', 'Урон 20–22. Против уязвимой 25–27, против стойкой 15–17.' FROM card_catalog WHERE code = 'pepelnyy-vivern';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Хвост виверна', 'ATTACK', 4, 0, 5, 'ATTACK', 'Урон 19–21. Против уязвимой 24–26, против стойкой 15–17.' FROM card_catalog WHERE code = 'pepelnyy-vivern';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('iskra-moroka', 'FAIRY', 'Искра морока', 'Фея короткого морока. Ломает удар врага и почти не держит прямой размен.', 'FINE', 3, 9, 6, 13, TRUE, 'fairy-iskra-moroka.png', 'Anime fantasy character card portrait, race FAIRY, hero Искра морока, small fairy of illusion sparks, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'iskra-moroka');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Укол искры', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'iskra-moroka';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Пыльца', 'HEAL', 3, 0, 2, 'HEAL', 'Лечит союзнику 3 стойкости.' FROM card_catalog WHERE code = 'iskra-moroka';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Морок', 'CURSE', 3, 3, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 3 ходов.' FROM card_catalog WHERE code = 'iskra-moroka';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Вспышка', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 11–13. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'iskra-moroka';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Сон-трава', 'CURSE', 2, 3, 4, 'DOT', 'Цель теряет 2 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'iskra-moroka';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('koroleva-rosy', 'FAIRY', 'Королева росы', 'Королева росяного сада. Лечит сильнее, чем бьёт, и усыпляет врага росой.', 'ELITE', 4, 9, 5, 15, TRUE, 'fairy-koroleva-rosy.png', 'Anime fantasy character card portrait, race FAIRY, hero Королева росы, dew queen with petal crown, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'koroleva-rosy');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Капля росы', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 10–12. Против уязвимой 13–15, против стойкой 8–10.' FROM card_catalog WHERE code = 'koroleva-rosy';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Сад королевы', 'HEAL', 5, 0, 2, 'HEAL', 'Лечит союзнику 5 стойкости.' FROM card_catalog WHERE code = 'koroleva-rosy';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Венец сна', 'CURSE', 3, 3, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 3 ходов.' FROM card_catalog WHERE code = 'koroleva-rosy';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Шип розы', 'ATTACK', 3, 0, 4, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 8–10.' FROM card_catalog WHERE code = 'koroleva-rosy';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Росяной мор', 'CURSE', 3, 3, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'koroleva-rosy';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('lisa-semi-khvostov', 'KITSUNE', 'Лиса семи хвостов', 'Кицунэ семи хвостов. Меняет личину, путает удар и заканчивает бой наваждением, а не тленом.', 'UNIQUE', 5, 10, 7, 14, TRUE, 'kitsune-lisa-semi-khvostov.png', 'Anime fantasy character card portrait, race KITSUNE, hero Лиса семи хвостов, seven-tailed fox spirit in silk, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'lisa-semi-khvostov');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Хвост-клинок', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 14–16. Против уязвимой 17–19, против стойкой 11–13.' FROM card_catalog WHERE code = 'lisa-semi-khvostov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Лисий обман', 'HEAL', 4, 0, 2, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'lisa-semi-khvostov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Смена личины', 'ATTACK', 2, 0, 3, 'ATTACK', 'Урон 13–15. Против уязвимой 16–18, против стойкой 10–12.' FROM card_catalog WHERE code = 'lisa-semi-khvostov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Седьмой хвост', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 15–17. Против уязвимой 19–21, против стойкой 11–13.' FROM card_catalog WHERE code = 'lisa-semi-khvostov';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Наваждение', 'CURSE', 4, 3, 5, 'WEAKEN', 'Удар цели слабее на 4 в течение 3 ходов.' FROM card_catalog WHERE code = 'lisa-semi-khvostov';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('ten-fonarya', 'KITSUNE', 'Тень фонаря', 'Кицунэ ночного фонаря. Бьёт из тени дважды и оставляет на цели тлеющий фитиль.', 'EPIC', 6, 8, 8, 13, TRUE, 'kitsune-ten-fonarya.png', 'Anime fantasy character card portrait, race KITSUNE, hero Тень фонаря, fox shadow beside a paper lantern, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'ten-fonarya');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Удар из тени', 'ATTACK', 3, 0, 2, 'ATTACK', 'Урон 14–16. Против уязвимой 18–20, против стойкой 11–13.' FROM card_catalog WHERE code = 'ten-fonarya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Двойник', 'ATTACK', 4, 0, 3, 'ATTACK', 'Урон 15–17. Против уязвимой 20–22, против стойкой 12–14.' FROM card_catalog WHERE code = 'ten-fonarya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Гаснущий свет', 'CURSE', 3, 2, 3, 'WEAKEN', 'Удар цели слабее на 3 в течение 2 ходов.' FROM card_catalog WHERE code = 'ten-fonarya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Прыжок фонаря', 'ATTACK', 5, 0, 4, 'ATTACK', 'Урон 16–18. Против уязвимой 21–23, против стойкой 13–15.' FROM card_catalog WHERE code = 'ten-fonarya';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Тлеющий фитиль', 'CURSE', 3, 3, 5, 'DOT', 'Цель теряет 3 стойкости в начале своего хода, 3 хода.' FROM card_catalog WHERE code = 'ten-fonarya';

INSERT INTO card_catalog (code, race_code, name, description, rarity, strength, intellect, damage, durability, drop_enabled, image_file, image_prompt, active, created_at, updated_at)
VALUES ('bazaltovyy-strazh', 'GOLEM', 'Базальтовый страж', 'Страж базальтовых врат. Держит самый большой запас стойкости и отвечает камнем, а не яростью.', 'ABSOLUTE', 8, 4, 6, 24, TRUE, 'golem-bazaltovyy-strazh.png', 'Anime fantasy character card portrait, race GOLEM, hero Базальтовый страж, basalt gate guardian with cracked stone armor, dramatic lighting, detailed costume, no text, no watermark, vertical composition', TRUE, NOW(), NOW())
ON CONFLICT (code) DO UPDATE SET
    race_code = EXCLUDED.race_code, name = EXCLUDED.name, description = EXCLUDED.description, rarity = EXCLUDED.rarity,
    strength = EXCLUDED.strength, intellect = EXCLUDED.intellect, damage = EXCLUDED.damage, durability = EXCLUDED.durability,
    drop_enabled = TRUE, image_file = EXCLUDED.image_file, image_prompt = EXCLUDED.image_prompt, active = TRUE, updated_at = NOW();
DELETE FROM card_skills WHERE catalog_id = (SELECT id FROM card_catalog WHERE code = 'bazaltovyy-strazh');
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 1, 'Каменный удар', 'ATTACK', 2, 0, 2, 'ATTACK', 'Урон 11–13. Против уязвимой 14–16, против стойкой 8–10.' FROM card_catalog WHERE code = 'bazaltovyy-strazh';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 2, 'Скол брони', 'HEAL', 4, 0, 3, 'HEAL', 'Лечит союзнику 4 стойкости.' FROM card_catalog WHERE code = 'bazaltovyy-strazh';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 3, 'Обвал', 'ATTACK', 3, 0, 3, 'ATTACK', 'Урон 12–14. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'bazaltovyy-strazh';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 4, 'Удар плиты', 'ATTACK', 4, 0, 4, 'ATTACK', 'Урон 13–15. Против уязвимой 17–19, против стойкой 10–12.' FROM card_catalog WHERE code = 'bazaltovyy-strazh';
INSERT INTO card_skills (catalog_id, slot, name, skill_type, power, duration_turns, mana_cost, effect_kind, description)
SELECT id, 5, 'Трещина', 'ATTACK', 3, 0, 5, 'ATTACK', 'Урон 12–14. Против уязвимой 15–17, против стойкой 9–11.' FROM card_catalog WHERE code = 'bazaltovyy-strazh';

DELETE FROM starter_drafts;
DELETE FROM card_rewards WHERE player_card_id IS NULL AND chosen_slot IS NULL;
UPDATE card_rewards SET player_card_id = NULL;
DELETE FROM player_deck_cards;
DELETE FROM player_decks;
DELETE FROM player_cards;
DELETE FROM player_deck_spells;
DELETE FROM player_spells;
