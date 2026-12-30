package ru.mvp.rpgsite.world;

import java.security.Principal;
import org.springframework.stereotype.Component;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.user.UserAccount;

@Component
public class WorldUsers {

    private final CardGameService game;

    public WorldUsers(CardGameService game) {
        this.game = game;
    }

    public UserAccount requireUser(Principal principal) {
        if (principal == null || principal.getName() == null) {
            throw new WorldForbiddenException("Нужно войти тем же логином и паролем, что на сайте.");
        }
        return game.requireUser(principal.getName());
    }

    public UserAccount requireGame(Principal principal) {
        UserAccount user = requireUser(principal);
        if (!game.hasAccess(user)) {
            throw new WorldForbiddenException("Сначала купите доступ к «Этому жестокому миру».");
        }
        game.ensureRating(user.getId());
        return user;
    }
}
