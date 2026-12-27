package ru.mvp.rpgsite.user;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import org.junit.jupiter.api.Test;
import ru.mvp.rpgsite.common.BusinessException;

class TelegramUsernameTest {

    @Test
    void acceptsAtFormat() {
        assertEquals("goodsweetie", TelegramUsername.normalize("@goodsweetie"));
        assertEquals("@goodsweetie", TelegramUsername.display("goodsweetie"));
    }

    @Test
    void rejectsMissingAtValue() {
        assertThrows(BusinessException.class, () -> TelegramUsername.normalize(" "));
    }

    @Test
    void rejectsTooShort() {
        assertThrows(BusinessException.class, () -> TelegramUsername.normalize("@abc"));
    }
}
