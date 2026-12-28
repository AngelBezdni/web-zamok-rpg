CREATE TABLE spell_catalog (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(64) NOT NULL UNIQUE,
    name            VARCHAR(80) NOT NULL,
    description     VARCHAR(255) NOT NULL,
    spell_type      VARCHAR(16) NOT NULL,
    power           INTEGER NOT NULL,
    duration_turns  INTEGER NOT NULL DEFAULT 0,
    mana_cost       INTEGER NOT NULL,
    rarity          VARCHAR(16) NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE
);

CREATE TABLE player_spells (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    spell_id        BIGINT NOT NULL REFERENCES spell_catalog (id),
    copies          INTEGER NOT NULL DEFAULT 1,
    UNIQUE (user_id, spell_id)
);

CREATE TABLE player_deck_spells (
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    slot            INTEGER NOT NULL,
    player_spell_id BIGINT NOT NULL REFERENCES player_spells (id),
    PRIMARY KEY (user_id, slot)
);

INSERT INTO spell_catalog (code, name, description, spell_type, power, duration_turns, mana_cost, rarity) VALUES
    ('fire-bolt', 'Огненная стрела', 'Наносит 4 урона выбранной карте соперника.', 'DAMAGE', 4, 0, 2, 'RARE'),
    ('frost-bolt', 'Ледяная стрела', 'Наносит 3 урона выбранной карте соперника.', 'DAMAGE', 3, 0, 2, 'RARE'),
    ('shadow-strike', 'Тёмный удар', 'Наносит 6 урона выбранной карте соперника.', 'DAMAGE', 6, 0, 4, 'EPIC'),
    ('death-touch', 'Касание смерти', 'Наносит 8 урона выбранной карте соперника.', 'DAMAGE', 8, 0, 5, 'LEGENDARY'),
    ('minor-heal', 'Малое исцеление', 'Восстанавливает 4 стойкости выбранной своей карте.', 'HEAL', 4, 0, 2, 'RARE'),
    ('life-light', 'Свет жизни', 'Восстанавливает 7 стойкости выбранной своей карте.', 'HEAL', 7, 0, 3, 'EPIC'),
    ('blood-shield', 'Щит крови', 'Восстанавливает 10 стойкости выбранной своей карте.', 'HEAL', 10, 0, 5, 'LEGENDARY'),
    ('blight', 'Порча', 'Ослабляет карту соперника на 2 на 2 хода.', 'WEAKEN', 2, 2, 3, 'RARE'),
    ('shackles', 'Оковы', 'Ослабляет карту соперника на 3 на 2 хода.', 'WEAKEN', 3, 2, 4, 'EPIC'),
    ('decay', 'Тлен', 'Вешает тлен 2 на 3 хода.', 'DOT', 2, 3, 3, 'RARE'),
    ('rot-seal', 'Печать гнили', 'Вешает тлен 3 на 2 хода.', 'DOT', 3, 2, 4, 'EPIC'),
    ('abyss-curse', 'Проклятие бездны', 'Вешает тлен 4 на 3 хода.', 'DOT', 4, 3, 5, 'LEGENDARY');
