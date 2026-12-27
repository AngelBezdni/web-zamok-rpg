CREATE UNIQUE INDEX users_telegram_username_lower_uidx
    ON users (LOWER(telegram_username))
    WHERE telegram_username IS NOT NULL;
