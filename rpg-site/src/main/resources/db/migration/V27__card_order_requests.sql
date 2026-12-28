CREATE TABLE card_order_requests (
    id               BIGSERIAL PRIMARY KEY,
    user_id          BIGINT NOT NULL REFERENCES users (id) ON DELETE CASCADE,
    kind             VARCHAR(16) NOT NULL,
    status           VARCHAR(16) NOT NULL DEFAULT 'NEW',
    name             VARCHAR(80) NOT NULL,
    code             VARCHAR(64),
    race_code        VARCHAR(16),
    class_code       VARCHAR(16),
    rarity           VARCHAR(16) NOT NULL,
    card_level       INTEGER NOT NULL,
    description      TEXT NOT NULL,
    action_text      TEXT NOT NULL,
    requirements     TEXT NOT NULL,
    damage           INTEGER NOT NULL,
    strength         INTEGER,
    intellect        INTEGER,
    durability       INTEGER,
    appearance       TEXT,
    spell_type       VARCHAR(16),
    power            INTEGER,
    duration_turns   INTEGER,
    mana_cost        INTEGER,
    image_prompt     TEXT,
    admin_note       TEXT,
    catalog_id       BIGINT,
    spell_id         BIGINT,
    created_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at       TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    CONSTRAINT card_order_kind_chk CHECK (kind IN ('CHARACTER', 'SPELL')),
    CONSTRAINT card_order_status_chk CHECK (status IN ('NEW', 'IN_PROGRESS', 'DONE', 'REJECTED')),
    CONSTRAINT card_order_level_chk CHECK (card_level BETWEEN 1 AND 5)
);

CREATE TABLE card_order_skills (
    id               BIGSERIAL PRIMARY KEY,
    request_id       BIGINT NOT NULL REFERENCES card_order_requests (id) ON DELETE CASCADE,
    slot             INTEGER NOT NULL,
    name             VARCHAR(80) NOT NULL,
    effect_kind      VARCHAR(16) NOT NULL,
    action_text      TEXT NOT NULL,
    requirements     TEXT NOT NULL,
    power            INTEGER NOT NULL,
    duration_turns   INTEGER NOT NULL DEFAULT 0,
    mana_cost        INTEGER NOT NULL,
    UNIQUE (request_id, slot)
);

CREATE INDEX card_order_requests_user_idx ON card_order_requests (user_id, created_at DESC);
CREATE INDEX card_order_requests_status_idx ON card_order_requests (status, created_at DESC);

ALTER TABLE spell_catalog ALTER COLUMN description TYPE TEXT;
