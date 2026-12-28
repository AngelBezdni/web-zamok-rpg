ALTER TABLE card_battles ADD COLUMN turn_started_at TIMESTAMPTZ NOT NULL DEFAULT NOW();

CREATE TABLE card_battle_chats (
    id          BIGSERIAL PRIMARY KEY,
    battle_id   BIGINT NOT NULL REFERENCES card_battles (id) ON DELETE CASCADE,
    user_id     BIGINT NOT NULL REFERENCES users (id),
    username    VARCHAR(64) NOT NULL,
    body        VARCHAR(200) NOT NULL,
    created_at  TIMESTAMPTZ NOT NULL DEFAULT NOW()
);

CREATE INDEX card_battle_chats_battle_idx ON card_battle_chats (battle_id, id);
