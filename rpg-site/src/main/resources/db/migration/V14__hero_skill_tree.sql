CREATE TABLE player_heroes (
    user_id         BIGINT PRIMARY KEY REFERENCES users (id) ON DELETE CASCADE,
    skill_points    INTEGER NOT NULL DEFAULT 1,
    blade_rank      INTEGER NOT NULL DEFAULT 0,
    ward_rank       INTEGER NOT NULL DEFAULT 0,
    will_rank       INTEGER NOT NULL DEFAULT 0
);
