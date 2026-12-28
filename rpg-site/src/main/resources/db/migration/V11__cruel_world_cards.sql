ALTER TABLE users ADD COLUMN card_game_access BOOLEAN NOT NULL DEFAULT FALSE;

ALTER TABLE products ADD COLUMN grants_card_access BOOLEAN NOT NULL DEFAULT FALSE;

INSERT INTO products (code, title, description, price_stars, price_rub, duration_days, subscription, active, turns_granted, sort_order, grants_card_access)
VALUES (
    'CARD_WORLD',
    'Этот жестокий мир',
    'Разовый доступ к карточной игре. Один раз покупаете и больше за вход не платите.',
    0,
    500,
    0,
    FALSE,
    TRUE,
    0,
    5,
    TRUE
);

CREATE TABLE card_races (
    code            VARCHAR(16) PRIMARY KEY,
    name            VARCHAR(40) NOT NULL,
    style           VARCHAR(80) NOT NULL,
    strength_note   VARCHAR(160) NOT NULL,
    weakness_note   VARCHAR(160) NOT NULL
);

CREATE TABLE card_race_matchups (
    attacker_code   VARCHAR(16) NOT NULL REFERENCES card_races (code),
    defender_code   VARCHAR(16) NOT NULL REFERENCES card_races (code),
    multiplier      NUMERIC(4, 2) NOT NULL,
    PRIMARY KEY (attacker_code, defender_code)
);

CREATE TABLE card_catalog (
    id              BIGSERIAL PRIMARY KEY,
    code            VARCHAR(64) NOT NULL UNIQUE,
    race_code       VARCHAR(16) NOT NULL REFERENCES card_races (code),
    name            VARCHAR(80) NOT NULL,
    description     TEXT NOT NULL,
    rarity          VARCHAR(16) NOT NULL,
    strength        INTEGER NOT NULL,
    intellect       INTEGER NOT NULL,
    damage          INTEGER NOT NULL,
    durability      INTEGER NOT NULL,
    drop_enabled    BOOLEAN NOT NULL DEFAULT TRUE,
    image_file      VARCHAR(120),
    image_prompt    TEXT NOT NULL,
    active          BOOLEAN NOT NULL DEFAULT TRUE,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE card_skills (
    id              BIGSERIAL PRIMARY KEY,
    catalog_id      BIGINT NOT NULL REFERENCES card_catalog (id) ON DELETE CASCADE,
    slot            INTEGER NOT NULL,
    name            VARCHAR(80) NOT NULL,
    skill_type      VARCHAR(16) NOT NULL,
    power           INTEGER NOT NULL,
    duration_turns  INTEGER NOT NULL DEFAULT 0,
    description     VARCHAR(255) NOT NULL,
    UNIQUE (catalog_id, slot)
);

CREATE TABLE player_cards (
    id              BIGSERIAL PRIMARY KEY,
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    catalog_id      BIGINT NOT NULL REFERENCES card_catalog (id),
    copies          INTEGER NOT NULL DEFAULT 1,
    stars           INTEGER NOT NULL DEFAULT 1,
    wins            INTEGER NOT NULL DEFAULT 0,
    rating          INTEGER NOT NULL DEFAULT 0,
    UNIQUE (user_id, catalog_id)
);

CREATE TABLE player_decks (
    user_id         BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    saved_at        TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE TABLE player_deck_cards (
    user_id         BIGINT NOT NULL REFERENCES player_decks (user_id) ON DELETE CASCADE,
    slot            INTEGER NOT NULL,
    player_card_id  BIGINT NOT NULL REFERENCES player_cards (id),
    PRIMARY KEY (user_id, slot)
);

CREATE TABLE player_card_ratings (
    user_id         BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    rating          INTEGER NOT NULL DEFAULT 1000,
    wins            INTEGER NOT NULL DEFAULT 0,
    losses          INTEGER NOT NULL DEFAULT 0,
    draws           INTEGER NOT NULL DEFAULT 0
);

CREATE TABLE card_match_queue (
    user_id             BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    queued_at           TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    challenge_user_id   BIGINT REFERENCES users (id) ON DELETE CASCADE
);

CREATE TABLE card_battles (
    id              BIGSERIAL PRIMARY KEY,
    public_id       VARCHAR(36) NOT NULL UNIQUE,
    player1_id      BIGINT NOT NULL REFERENCES users (id),
    player2_id      BIGINT NOT NULL REFERENCES users (id),
    status          VARCHAR(16) NOT NULL,
    turn_user_id    BIGINT NOT NULL REFERENCES users (id),
    winner_id       BIGINT REFERENCES users (id),
    state_json      TEXT NOT NULL,
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    finished_at     TIMESTAMPTZ
);

CREATE INDEX card_battles_player1_idx ON card_battles (player1_id, status);
CREATE INDEX card_battles_player2_idx ON card_battles (player2_id, status);

CREATE TABLE card_rewards (
    id              BIGSERIAL PRIMARY KEY,
    battle_id       BIGINT NOT NULL REFERENCES card_battles (id) ON DELETE CASCADE,
    user_id         BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    catalog_id      BIGINT NOT NULL REFERENCES card_catalog (id),
    player_card_id  BIGINT NOT NULL REFERENCES player_cards (id),
    created_at      TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

INSERT INTO card_races (code, name, style, strength_note, weakness_note) VALUES
    ('VAMPIRE', 'Вампиры', 'урон и вампиризм', 'высокий урон, лечение от удара', 'слабы в затяжной партии'),
    ('DEMON', 'Демоны', 'сила и пробитие', 'высокий базовый урон', 'слабый интеллект'),
    ('WEREWOLF', 'Оборотни', 'скорость и серия ударов', 'бонус серии ударов', 'слабы против людей и големов'),
    ('ORC', 'Орки', 'грубая сила', 'самая высокая сила', 'низкий интеллект'),
    ('HUMAN', 'Люди', 'баланс и строй', 'ровные показатели и строй', 'нет яркого превосходства'),
    ('ELF', 'Эльфы', 'интеллект и точность', 'высокий интеллект', 'низкая сила'),
    ('UNDEAD', 'Нежить', 'стойкость', 'высокая стойкость', 'слабый урон'),
    ('ANGEL', 'Ангелы', 'защита и свет', 'снижают урон союзникам', 'слабый собственный урон'),
    ('DRAGON', 'Дракониды', 'мощный одиночный удар', 'высокий урон', 'дорогой рост'),
    ('FAIRY', 'Феи', 'иллюзии и ослабление', 'режут силу врага', 'очень низкая стойкость'),
    ('KITSUNE', 'Кицунэ', 'обман и смена цели', 'интеллект и обман', 'средние показатели без навыка'),
    ('GOLEM', 'Големы', 'броня', 'огромная стойкость', 'медленный набор урона');

INSERT INTO card_race_matchups (attacker_code, defender_code, multiplier)
SELECT a.code, d.code,
       CASE
           WHEN a.code = d.code THEN 1.00
           ELSE COALESCE(m.multiplier, 1.00)
       END
FROM card_races a
CROSS JOIN card_races d
LEFT JOIN (VALUES
    ('VAMPIRE','DEMON',0.80),('VAMPIRE','WEREWOLF',0.80),('VAMPIRE','HUMAN',1.25),('VAMPIRE','ELF',1.25),('VAMPIRE','ANGEL',0.80),('VAMPIRE','GOLEM',0.80),
    ('DEMON','VAMPIRE',1.25),('DEMON','ELF',0.80),('DEMON','UNDEAD',1.25),('DEMON','ANGEL',0.80),('DEMON','KITSUNE',0.80),
    ('WEREWOLF','VAMPIRE',1.25),('WEREWOLF','ORC',1.25),('WEREWOLF','HUMAN',0.80),('WEREWOLF','UNDEAD',0.80),('WEREWOLF','GOLEM',0.80),
    ('ORC','WEREWOLF',0.80),('ORC','HUMAN',1.25),('ORC','ELF',0.80),('ORC','FAIRY',1.25),
    ('HUMAN','VAMPIRE',0.80),('HUMAN','WEREWOLF',1.25),('HUMAN','ORC',0.80),('HUMAN','UNDEAD',1.25),('HUMAN','DRAGON',0.80),
    ('ELF','VAMPIRE',0.80),('ELF','DEMON',1.25),('ELF','ORC',1.25),('ELF','UNDEAD',0.80),('ELF','FAIRY',0.80),
    ('UNDEAD','DEMON',0.80),('UNDEAD','WEREWOLF',1.25),('UNDEAD','HUMAN',0.80),('UNDEAD','ELF',1.25),('UNDEAD','ANGEL',0.80),
    ('ANGEL','VAMPIRE',1.25),('ANGEL','DEMON',1.25),('ANGEL','UNDEAD',1.25),('ANGEL','DRAGON',0.80),('ANGEL','KITSUNE',0.80),
    ('DRAGON','HUMAN',1.25),('DRAGON','ANGEL',1.25),('DRAGON','KITSUNE',0.80),('DRAGON','GOLEM',0.80),
    ('FAIRY','ORC',0.80),('FAIRY','ELF',1.25),('FAIRY','KITSUNE',1.25),('FAIRY','GOLEM',0.80),
    ('KITSUNE','DEMON',1.25),('KITSUNE','ANGEL',1.25),('KITSUNE','DRAGON',1.25),('KITSUNE','FAIRY',0.80),('KITSUNE','GOLEM',0.80),
    ('GOLEM','VAMPIRE',1.25),('GOLEM','WEREWOLF',1.25),('GOLEM','ORC',1.25),('GOLEM','DRAGON',1.25),('GOLEM','FAIRY',1.25),('GOLEM','KITSUNE',1.25)
) AS m(attacker, defender, multiplier)
  ON m.attacker = a.code AND m.defender = d.code;
