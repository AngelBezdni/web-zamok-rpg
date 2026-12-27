package ru.mvp.rpgsite.user;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import ru.mvp.rpgsite.common.BusinessException;

class PasswordPolicyTest {

    private final PasswordPolicy policy = new PasswordPolicy();

    @Test
    void acceptsStrongPassword() {
        assertDoesNotThrow(() -> policy.validate("hero_one", "Tavern42"));
    }

    @Test
    void rejectsShortPassword() {
        assertThrows(BusinessException.class, () -> policy.validate("hero_one", "Ab1"));
    }

    @Test
    void rejectsPasswordWithoutUppercase() {
        assertThrows(BusinessException.class, () -> policy.validate("hero_one", "tavern42"));
    }

    @Test
    void rejectsPasswordEqualToUsername() {
        assertThrows(BusinessException.class, () -> policy.validate("Tavern42", "Tavern42"));
    }
}
