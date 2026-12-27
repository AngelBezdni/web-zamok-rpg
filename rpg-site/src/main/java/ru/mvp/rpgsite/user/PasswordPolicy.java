package ru.mvp.rpgsite.user;

import java.util.Locale;
import java.util.Set;
import org.springframework.stereotype.Component;

@Component
public class PasswordPolicy {

    private static final Set<String> WEAK = Set.of(
            "password", "password1", "password12", "password123",
            "qwerty123", "qwertyui", "12345678", "123456789",
            "11111111", "admin123", "letmein1", "welcome1",
            "iloveyou", "abc12345", "passw0rd", "Password1"
    );

    public void validate(String username, String password) {
        if (password == null || password.length() < 8) {
            throw new ru.mvp.rpgsite.common.BusinessException("Пароль должен быть не короче 8 символов.");
        }
        if (password.length() > 72) {
            throw new ru.mvp.rpgsite.common.BusinessException("Пароль должен быть не длиннее 72 символов.");
        }
        boolean lower = false;
        boolean upper = false;
        boolean digit = false;
        for (int i = 0; i < password.length(); i++) {
            char ch = password.charAt(i);
            if (Character.isLowerCase(ch)) {
                lower = true;
            } else if (Character.isUpperCase(ch)) {
                upper = true;
            } else if (Character.isDigit(ch)) {
                digit = true;
            }
        }
        if (!lower || !upper || !digit) {
            throw new ru.mvp.rpgsite.common.BusinessException(
                    "Пароль слишком простой: нужны строчная буква, заглавная буква и цифра.");
        }
        if (username != null && password.equalsIgnoreCase(username)) {
            throw new ru.mvp.rpgsite.common.BusinessException("Пароль не должен совпадать с логином.");
        }
        if (WEAK.contains(password.toLowerCase(Locale.ROOT)) || WEAK.contains(password)) {
            throw new ru.mvp.rpgsite.common.BusinessException("Этот пароль слишком простой. Выберите другой.");
        }
    }
}
