package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.List;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class PlayerCardAdminService {

    private final UserAccountRepository users;
    private final PlayerCardRepository playerCards;
    private final PlayerSpellRepository playerSpells;
    private final PlayerDeckRepository decks;
    private final PlayerDeckCardRepository deckCards;
    private final PlayerDeckSpellRepository deckSpells;
    private final CardCatalogRepository catalog;
    private final SpellCatalogRepository spells;
    private final CardRewardRepository rewards;
    private final StarterDraftRepository drafts;
    private final TrainingOpponent training;

    public PlayerCardAdminService(
            UserAccountRepository users,
            PlayerCardRepository playerCards,
            PlayerSpellRepository playerSpells,
            PlayerDeckRepository decks,
            PlayerDeckCardRepository deckCards,
            PlayerDeckSpellRepository deckSpells,
            CardCatalogRepository catalog,
            SpellCatalogRepository spells,
            CardRewardRepository rewards,
            StarterDraftRepository drafts,
            TrainingOpponent training
    ) {
        this.users = users;
        this.playerCards = playerCards;
        this.playerSpells = playerSpells;
        this.decks = decks;
        this.deckCards = deckCards;
        this.deckSpells = deckSpells;
        this.catalog = catalog;
        this.spells = spells;
        this.rewards = rewards;
        this.drafts = drafts;
        this.training = training;
    }

    @Transactional(readOnly = true)
    public List<PlayerRow> players() {
        List<PlayerRow> rows = new ArrayList<>();
        for (UserAccount user : users.findAllByOrderByCreatedAtDesc()) {
            rows.add(new PlayerRow(
                    user.getId(),
                    user.getUsername(),
                    playerCards.countByUserId(user.getId()),
                    playerSpells.countByUserId(user.getId())
            ));
        }
        return rows;
    }

    @Transactional(readOnly = true)
    public PlayerCardsView player(Long userId) {
        UserAccount user = users.findById(userId)
                .orElseThrow(() -> new BusinessException("Пользователь не найден."));
        List<OwnedCardRow> cards = new ArrayList<>();
        for (PlayerCard owned : playerCards.findByUserIdOrderByIdAsc(userId)) {
            CardCatalog card = catalog.findById(owned.getCatalogId()).orElse(null);
            cards.add(new OwnedCardRow(
                    owned.getId(),
                    card == null ? "Карта удалена из каталога" : card.getName(),
                    card == null ? "" : CardRules.raceName(card.getRaceCode()),
                    card == null ? "" : CardRules.rarityLabel(card.getRarity()),
                    owned.getStars(),
                    owned.getCopies()
            ));
        }
        List<OwnedSpellRow> ownedSpells = new ArrayList<>();
        for (PlayerSpell owned : playerSpells.findByUserIdOrderByIdAsc(userId)) {
            SpellCatalog spell = spells.findById(owned.getSpellId()).orElse(null);
            ownedSpells.add(new OwnedSpellRow(
                    owned.getId(),
                    spell == null ? "Заклинание удалено из каталога" : spell.getName(),
                    spell == null ? "" : CardRules.rarityLabel(spell.getRarity()),
                    owned.getCopies()
            ));
        }
        return new PlayerCardsView(user.getId(), user.getUsername(), cards, ownedSpells);
    }

    @Transactional
    public void deleteCard(Long userId, Long playerCardId) {
        PlayerCard card = playerCards.findByIdAndUserId(playerCardId, userId)
                .orElseThrow(() -> new BusinessException("Карта игрока не найдена."));
        detachCard(card);
        playerCards.delete(card);
        clearIfEmpty(userId);
    }

    @Transactional
    public void deleteSpell(Long userId, Long playerSpellId) {
        PlayerSpell spell = playerSpells.findByIdAndUserId(playerSpellId, userId)
                .orElseThrow(() -> new BusinessException("Заклинание игрока не найдено."));
        deckSpells.deleteByUserId(userId);
        playerSpells.delete(spell);
    }

    @Transactional
    public void clearUser(Long userId) {
        users.findById(userId).orElseThrow(() -> new BusinessException("Пользователь не найден."));
        clearUserCards(userId);
        restockBotIfNeeded(userId);
    }

    @Transactional
    public int clearAll() {
        int usersCleared = 0;
        for (UserAccount user : users.findAll()) {
            if (playerCards.countByUserId(user.getId()) > 0 || playerSpells.countByUserId(user.getId()) > 0
                    || drafts.existsById(user.getId())) {
                usersCleared++;
            }
            clearUserCards(user.getId());
        }
        training.ensureReady();
        return usersCleared;
    }

    private void clearUserCards(Long userId) {
        drafts.deleteById(userId);
        for (CardReward reward : rewards.findByUserIdAndPlayerCardIdIsNullAndChosenSlotIsNull(userId)) {
            rewards.delete(reward);
        }
        for (PlayerCard card : playerCards.findByUserIdOrderByIdAsc(userId)) {
            detachCard(card);
        }
        deckCards.deleteByUserId(userId);
        if (decks.existsById(userId)) {
            decks.deleteById(userId);
        }
        playerCards.deleteByUserId(userId);
        deckSpells.deleteByUserId(userId);
        playerSpells.deleteByUserId(userId);
    }

    private void detachCard(PlayerCard card) {
        for (CardReward reward : rewards.findByPlayerCardId(card.getId())) {
            reward.setPlayerCardId(null);
            rewards.save(reward);
        }
        boolean inDeck = deckCards.findByUserIdOrderBySlotAsc(card.getUserId()).stream()
                .anyMatch(slot -> card.getId().equals(slot.getPlayerCardId()));
        if (inDeck) {
            deckCards.deleteByUserId(card.getUserId());
            if (decks.existsById(card.getUserId())) {
                decks.deleteById(card.getUserId());
            }
        }
    }

    private void clearIfEmpty(Long userId) {
        if (playerCards.countByUserId(userId) == 0) {
            drafts.deleteById(userId);
            deckCards.deleteByUserId(userId);
            if (decks.existsById(userId)) {
                decks.deleteById(userId);
            }
        }
        restockBotIfNeeded(userId);
    }

    private void restockBotIfNeeded(Long userId) {
        users.findById(userId).ifPresent(user -> {
            if (training.isBot(user)) {
                training.ensureReady();
            }
        });
    }

    public record PlayerRow(Long id, String username, long cards, long spells) {
    }

    public record OwnedCardRow(Long id, String name, String raceName, String rarityLabel, int stars, int copies) {
    }

    public record OwnedSpellRow(Long id, String name, String rarityLabel, int copies) {
    }

    public record PlayerCardsView(Long userId, String username, List<OwnedCardRow> cards, List<OwnedSpellRow> spells) {
    }
}
