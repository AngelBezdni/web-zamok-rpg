package ru.mvp.rpgsite.cards;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;

@Service
public class SpellService {

    private final SpellCatalogRepository catalog;
    private final PlayerSpellRepository playerSpells;
    private final PlayerDeckSpellRepository deckSpells;

    public SpellService(
            SpellCatalogRepository catalog,
            PlayerSpellRepository playerSpells,
            PlayerDeckSpellRepository deckSpells
    ) {
        this.catalog = catalog;
        this.playerSpells = playerSpells;
        this.deckSpells = deckSpells;
    }

    @Transactional
    public void ensureLoadout(Long userId) {
        for (SpellCatalog spell : catalog.findByActiveTrueOrderByManaCostAscNameAsc()) {
            if (playerSpells.findByUserIdAndSpellId(userId, spell.getId()).isEmpty()) {
                PlayerSpell owned = new PlayerSpell();
                owned.setUserId(userId);
                owned.setSpellId(spell.getId());
                owned.setCopies(1);
                playerSpells.save(owned);
            }
        }
    }

    @Transactional
    public void ensureBotLoadout(Long userId) {
        for (SpellCatalog spell : catalog.findByActiveTrueOrderByManaCostAscNameAsc()) {
            if (playerSpells.findByUserIdAndSpellId(userId, spell.getId()).isEmpty()) {
                PlayerSpell owned = new PlayerSpell();
                owned.setUserId(userId);
                owned.setSpellId(spell.getId());
                owned.setCopies(1);
                playerSpells.save(owned);
            }
        }
        fillDeckIfReady(userId);
    }

    private void fillDeckIfReady(Long userId) {
        if (deckSpells.findByUserIdOrderBySlotAsc(userId).isEmpty()) {
            List<Long> ids = playerSpells.findByUserIdOrderByIdAsc(userId).stream()
                    .map(PlayerSpell::getId)
                    .limit(CardRules.SPELL_DECK_SIZE)
                    .toList();
            if (!ids.isEmpty()) {
                saveDeckIds(userId, ids);
            }
        }
    }

    @Transactional(readOnly = true)
    public List<SpellView> collection(Long userId) {
        List<SpellView> views = new ArrayList<>();
        for (PlayerSpell owned : playerSpells.findByUserIdOrderByIdAsc(userId)) {
            views.add(view(owned));
        }
        return views;
    }

    @Transactional(readOnly = true)
    public List<SpellView> deck(Long userId) {
        List<SpellView> views = new ArrayList<>();
        for (PlayerDeckSpell slot : deckSpells.findByUserIdOrderBySlotAsc(userId)) {
            PlayerSpell owned = playerSpells.findById(slot.getPlayerSpellId()).orElse(null);
            if (owned != null) {
                views.add(view(owned));
            }
        }
        return views;
    }

    @Transactional(readOnly = true)
    public boolean hasSavedDeck(Long userId) {
        return deckSpells.findByUserIdOrderBySlotAsc(userId).size() <= CardRules.SPELL_DECK_SIZE;
    }

    @Transactional
    public void saveDeck(UserAccount user, List<Long> playerSpellIds) {
        List<Long> chosen = playerSpellIds == null ? List.of() : playerSpellIds.stream()
                .filter(id -> id != null)
                .toList();
        if (chosen.size() > CardRules.SPELL_DECK_SIZE) {
            throw new BusinessException("С собой можно взять не больше 10 заклинаний.");
        }
        Map<Long, Boolean> unique = new LinkedHashMap<>();
        for (Long id : chosen) {
            if (unique.put(id, Boolean.TRUE) != null) {
                throw new BusinessException("Заклинания в колоде не должны повторяться.");
            }
            playerSpells.findByIdAndUserId(id, user.getId())
                    .orElseThrow(() -> new BusinessException("В колоду можно класть только свои заклинания."));
        }
        saveDeckIds(user.getId(), chosen);
    }

    public String codeOf(Long spellId) {
        if (spellId == null) {
            return null;
        }
        return catalog.findById(spellId).map(SpellCatalog::getCode).orElse(null);
    }

    public SpellView view(PlayerSpell owned) {
        SpellCatalog spell = catalog.findById(owned.getSpellId())
                .orElseThrow(() -> new BusinessException("Заклинание не найдено."));
        return new SpellView(
                owned.getId(),
                spell.getId(),
                spell.getCode(),
                spell.getName(),
                spell.getDescription(),
                spell.getSpellType(),
                spell.getPower(),
                spell.getDurationTurns(),
                "HEAL".equals(spell.getSpellType()) ? CardRules.healManaCost(spell.getPower()) : spell.getManaCost(),
                spell.getRarity(),
                CardRules.rarityLabel(spell.getRarity()),
                owned.getCopies()
        );
    }

    private void saveDeckIds(Long userId, List<Long> playerSpellIds) {
        deckSpells.deleteByUserId(userId);
        for (int slot = 0; slot < playerSpellIds.size(); slot++) {
            PlayerDeckSpell card = new PlayerDeckSpell();
            card.setUserId(userId);
            card.setSlot(slot);
            card.setPlayerSpellId(playerSpellIds.get(slot));
            deckSpells.save(card);
        }
    }

    public record SpellView(
            Long playerSpellId,
            Long spellId,
            String code,
            String name,
            String description,
            String spellType,
            int power,
            int durationTurns,
            int manaCost,
            String rarity,
            String rarityLabel,
            int copies
    ) {
    }
}
