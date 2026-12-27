package ru.mvp.rpgsite.user;

import java.util.Locale;
import java.util.regex.Pattern;
import ru.mvp.rpgsite.common.BusinessException;

public final class TelegramUsername {

    private static final Pattern VALUE = Pattern.compile("^[a-z][a-z0-9_]{4,31}$");

    private TelegramUsername() {
    }

    public static String normalize(String raw) {
        if (raw == null || raw.isBlank()) {
            throw new BusinessException("Укажите логин Telegram в формате @goodsweetie.");
        }
        String value = raw.trim();
        if (value.startsWith("@")) {
            value = value.substring(1);
        }
        value = value.toLowerCase(Locale.ROOT);
        if (!VALUE.matcher(value).matches()) {
            throw new BusinessException("Логин Telegram: формат @goodsweetie, латиница, 5–32 символа, начинается с буквы.");
        }
        return value;
    }

    public static String display(String stored) {
        if (stored == null || stored.isBlank()) {
            return null;
        }
        return stored.startsWith("@") ? stored : "@" + stored;
    }
}
