package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.UUID;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Component
public class TrainingOpponent implements ApplicationRunner {

    public static final String USERNAME = "Тренировка";

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final CardGameService game;
    private final CardCatalogRepository catalog;
    private final PlayerCardRepository playerCards;
    private final SpellService spells;

    public TrainingOpponent(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            CardGameService game,
            CardCatalogRepository catalog,
            PlayerCardRepository playerCards,
            SpellService spells
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.game = game;
        this.catalog = catalog;
        this.playerCards = playerCards;
        this.spells = spells;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        ensureReady();
    }

    @Transactional
    public UserAccount ensureReady() {
        UserAccount bot = users.findByUsernameIgnoreCase(USERNAME).orElseGet(UserAccount::new);
        if (bot.getId() == null) {
            bot.setUsername(USERNAME);
            bot.setPasswordHash(passwordEncoder.encode(UUID.randomUUID().toString()));
            bot.setEmailVerified(false);
        }
        bot.setRole("USER");
        bot.setCardGameAccess(true);
        bot = users.save(bot);
        game.ensureRating(bot.getId());
        game.ensureHero(bot.getId());
        if (!game.hasCollection(bot.getId())) {
            List<CardCatalog> starter = catalog.findByRaceCodeAndActiveTrueOrderByNameAsc("VAMPIRE");
            if (starter.size() < CardRules.DECK_SIZE) {
                starter = catalog.findAllByOrderByRaceCodeAscNameAsc().stream().filter(CardCatalog::isActive).toList();
            }
            for (int i = 0; i < Math.min(8, starter.size()); i++) {
                game.grantCard(bot.getId(), starter.get(i));
            }
        }
        if (!game.hasSavedDeck(bot.getId())) {
            List<Long> ids = playerCards.findByUserIdOrderByRatingDesc(bot.getId()).stream()
                    .map(PlayerCard::getId)
                    .limit(CardRules.DECK_SIZE)
                    .toList();
            if (ids.size() == CardRules.DECK_SIZE) {
                game.saveDeck(bot, ids);
            }
        }
        spells.ensureBotLoadout(bot.getId());
        return bot;
    }

    public boolean isBot(UserAccount user) {
        return user != null && USERNAME.equalsIgnoreCase(user.getUsername());
    }

    public boolean isBotId(Long userId) {
        if (userId == null) {
            return false;
        }
        return users.findById(userId).map(this::isBot).orElse(false);
    }
}
