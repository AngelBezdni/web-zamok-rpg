package ru.mvp.rpgsite.cards;

import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class CardGameService {

    private final UserAccountRepository users;
    private final CardRaceRepository races;
    private final CardCatalogRepository catalog;
    private final CardSkillRepository skills;
    private final PlayerCardRepository playerCards;
    private final PlayerDeckRepository decks;
    private final PlayerDeckCardRepository deckCards;
    private final PlayerCardRatingRepository ratings;
    private final PlayerHeroRepository heroes;
    private final CardImageStorage images;

    public CardGameService(
            UserAccountRepository users,
            CardRaceRepository races,
            CardCatalogRepository catalog,
            CardSkillRepository skills,
            PlayerCardRepository playerCards,
            PlayerDeckRepository decks,
            PlayerDeckCardRepository deckCards,
            PlayerCardRatingRepository ratings,
            PlayerHeroRepository heroes,
            CardImageStorage images
    ) {
        this.users = users;
        this.races = races;
        this.catalog = catalog;
        this.skills = skills;
        this.playerCards = playerCards;
        this.decks = decks;
        this.deckCards = deckCards;
        this.ratings = ratings;
        this.heroes = heroes;
        this.images = images;
    }

    @Transactional(readOnly = true)
    public UserAccount requireUser(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
    }

    public boolean hasAccess(UserAccount user) {
        return user.isAdmin() || user.isCardGameAccess();
    }

    @Transactional
    public void grantAccess(UserAccount user) {
        UserAccount locked = users.findByIdForUpdate(user.getId())
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
        locked.setCardGameAccess(true);
        users.save(locked);
        ensureRating(locked.getId());
    }

    @Transactional
    public PlayerCardRating ensureRating(Long userId) {
        return ratings.findById(userId).orElseGet(() -> {
            PlayerCardRating rating = new PlayerCardRating();
            rating.setUserId(userId);
            return ratings.save(rating);
        });
    }

    @Transactional
    public PlayerHero ensureHero(Long userId) {
        return heroes.findById(userId).orElseGet(() -> {
            PlayerHero hero = new PlayerHero();
            hero.setUserId(userId);
            hero.setSkillPoints(1);
            return heroes.save(hero);
        });
    }

    @Transactional
    public PlayerHero upgradeHero(UserAccount user, String branch) {
        if (!List.of("BLADE", "WARD", "WILL").contains(branch)) {
            throw new BusinessException("Выберите ветку: клинок, оберег или воля.");
        }
        PlayerHero hero = ensureHero(user.getId());
        int rank = HeroTree.rankOf(hero, branch);
        if (rank >= HeroTree.MAX_RANK) {
            throw new BusinessException("Эта ветка уже прокачана до конца.");
        }
        int cost = HeroTree.upgradeCost(rank);
        if (hero.getSkillPoints() < cost) {
            throw new BusinessException("Не хватает очков героя. Нужно " + cost + ".");
        }
        hero.setSkillPoints(hero.getSkillPoints() - cost);
        HeroTree.setRank(hero, branch, rank + 1);
        return heroes.save(hero);
    }

    @Transactional
    public void grantHeroPoint(Long userId) {
        PlayerHero hero = ensureHero(userId);
        hero.setSkillPoints(hero.getSkillPoints() + 1);
        heroes.save(hero);
    }

    @Transactional(readOnly = true)
    public List<CardRace> races() {
        return races.findAllByOrderByNameAsc();
    }

    @Transactional(readOnly = true)
    public boolean hasCollection(Long userId) {
        return !playerCards.findByUserIdOrderByRatingDesc(userId).isEmpty();
    }

    @Transactional
    public void grantStarter(UserAccount user, String raceCode) {
        if (!hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        if (hasCollection(user.getId())) {
            throw new BusinessException("Стартовая колода уже выдана.");
        }
        CardRace race = races.findById(raceCode)
                .orElseThrow(() -> new BusinessException("Раса не найдена."));
        List<CardCatalog> starter = catalog.findByRaceCodeAndActiveTrueOrderByNameAsc(race.getCode());
        if (starter.size() < 8) {
            throw new BusinessException("Для этой расы ещё нет 8 карт.");
        }
        ensureRating(user.getId());
        List<Long> ids = new ArrayList<>();
        for (int i = 0; i < 8; i++) {
            ids.add(grantCard(user.getId(), starter.get(i)).getId());
        }
        saveDeck(user, ids.subList(0, CardRules.DECK_SIZE));
        ensureHero(user.getId());
    }

    @Transactional
    public PlayerCard grantCard(Long userId, CardCatalog card) {
        PlayerCard owned = playerCards.findByUserIdAndCatalogId(userId, card.getId()).orElse(null);
        if (owned == null) {
            owned = new PlayerCard();
            owned.setUserId(userId);
            owned.setCatalogId(card.getId());
            owned.setCopies(1);
            owned.setStars(1);
        } else {
            owned.setCopies(owned.getCopies() + 1);
        }
        refreshCardRating(owned, card);
        return playerCards.save(owned);
    }

    @Transactional(readOnly = true)
    public List<CardView> collection(Long userId) {
        List<CardView> views = new ArrayList<>();
        for (PlayerCard playerCard : playerCards.findByUserIdOrderByRatingDesc(userId)) {
            views.add(view(playerCard));
        }
        return views;
    }

    @Transactional(readOnly = true)
    public CardView requireOwnCard(Long userId, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, userId)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        return view(playerCard);
    }

    @Transactional
    public void merge(UserAccount user, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, user.getId())
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        int cost = CardRules.mergeCost(playerCard.getStars());
        if (cost < 0) {
            throw new BusinessException("Карта уже достигла 5 звёзд.");
        }
        if (playerCard.getCopies() < cost) {
            throw new BusinessException("Не хватает копий для сложения.");
        }
        playerCard.setCopies(playerCard.getCopies() - cost + 1);
        raiseStar(playerCard);
    }

    @Transactional
    public void train(UserAccount user, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, user.getId())
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        int needed = CardRules.winsNeeded(playerCard.getStars());
        if (needed < 0) {
            throw new BusinessException("Карта уже достигла 5 звёзд.");
        }
        if (playerCard.getWins() < needed) {
            throw new BusinessException("Для повышения уровня нужно " + needed + " побед этой карты. Сейчас " + playerCard.getWins() + ".");
        }
        raiseStar(playerCard);
    }

    private void raiseStar(PlayerCard playerCard) {
        playerCard.setStars(playerCard.getStars() + 1);
        CardCatalog card = catalog.findById(playerCard.getCatalogId())
                .orElseThrow(() -> new BusinessException("Карта каталога не найдена."));
        refreshCardRating(playerCard, card);
        playerCards.save(playerCard);
    }

    @Transactional(readOnly = true)
    public List<CardView> deck(Long userId) {
        List<CardView> views = new ArrayList<>();
        for (PlayerDeckCard slot : deckCards.findByUserIdOrderBySlotAsc(userId)) {
            PlayerCard playerCard = playerCards.findById(slot.getPlayerCardId()).orElse(null);
            if (playerCard != null) {
                views.add(view(playerCard));
            }
        }
        return views;
    }

    @Transactional(readOnly = true)
    public boolean hasSavedDeck(Long userId) {
        return deckCards.findByUserIdOrderBySlotAsc(userId).size() == CardRules.DECK_SIZE;
    }

    @Transactional
    public void saveDeck(UserAccount user, List<Long> playerCardIds) {
        if (playerCardIds == null || playerCardIds.size() != CardRules.DECK_SIZE) {
            throw new BusinessException("В колоде должно быть ровно 5 карт.");
        }
        Map<Long, Boolean> unique = new LinkedHashMap<>();
        for (Long id : playerCardIds) {
            if (id == null || unique.put(id, Boolean.TRUE) != null) {
                throw new BusinessException("В колоде не должно быть пустых или повторённых слотов.");
            }
            playerCards.findByIdAndUserId(id, user.getId())
                    .orElseThrow(() -> new BusinessException("В колоду можно класть только свои карты."));
        }
        PlayerDeck deck = decks.findById(user.getId()).orElseGet(PlayerDeck::new);
        deck.setUserId(user.getId());
        deck.setSavedAt(Instant.now());
        decks.save(deck);
        deckCards.deleteByUserId(user.getId());
        for (int slot = 0; slot < playerCardIds.size(); slot++) {
            PlayerDeckCard card = new PlayerDeckCard();
            card.setUserId(user.getId());
            card.setSlot(slot);
            card.setPlayerCardId(playerCardIds.get(slot));
            deckCards.save(card);
        }
    }

    @Transactional(readOnly = true)
    public List<PlayerCardRating> ratingTable() {
        return ratings.findAllByOrderByRatingDescWinsDesc();
    }

    @Transactional(readOnly = true)
    public List<PlayerCard> topCards() {
        return playerCards.findTop50ByOrderByRatingDesc();
    }

    public CardView view(PlayerCard playerCard) {
        CardCatalog card = catalog.findById(playerCard.getCatalogId())
                .orElseThrow(() -> new BusinessException("Карта каталога не найдена."));
        CardRace race = races.findById(card.getRaceCode()).orElse(null);
        int stars = playerCard.getStars();
        int[] bonus = starBonus(stars);
        List<SkillLine> skillLines = new ArrayList<>();
        for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(card.getId())) {
            boolean open = skill.getSlot() <= CardRules.openSkills(stars);
            int power = open ? CardRules.skillPower(skill.getPower(), stars) : skill.getPower();
            skillLines.add(new SkillLine(
                    skill.getSlot(),
                    skill.getName(),
                    skill.getSkillType(),
                    power,
                    skill.getDurationTurns(),
                    skill.getDescription(),
                    CardRules.skillEffect(
                            skill.getSkillType(),
                            skill.getSlot(),
                            power,
                            skill.getDurationTurns(),
                            card.getStrength() + bonus[0],
                            card.getIntellect() + bonus[1],
                            card.getDamage() + bonus[2]
                    ),
                    open
            ));
        }
        String imageUrl = card.getImageFile() != null && images.exists(card.getImageFile())
                ? "/cards/images/" + card.getImageFile()
                : null;
        return new CardView(
                playerCard.getId(),
                card.getId(),
                card.getCode(),
                card.getName(),
                card.getRaceCode(),
                race == null ? card.getRaceCode() : race.getName(),
                card.getDescription(),
                card.getRarity(),
                CardRules.rarityLabel(card.getRarity()),
                card.getStrength() + bonus[0],
                card.getIntellect() + bonus[1],
                card.getDamage() + bonus[2],
                card.getDurability() + bonus[3],
                CardRules.accuracy(card.getIntellect() + bonus[1]),
                CardRules.missChance(card.getIntellect() + bonus[1]),
                playerCard.getStars(),
                playerCard.getCopies(),
                playerCard.getWins(),
                playerCard.getRating(),
                card.getImagePrompt(),
                card.getImageFile(),
                imageUrl,
                skillLines,
                CardRules.mergeCost(playerCard.getStars()),
                CardRules.winsNeeded(playerCard.getStars()),
                CardRules.copiesWord(Math.max(0, CardRules.mergeCost(playerCard.getStars()))),
                CardRules.winsWord(Math.max(0, CardRules.winsNeeded(playerCard.getStars()))),
                CardRules.openSkills(stars),
                CardRules.mergeCost(playerCard.getStars()) > 0
                        && playerCard.getCopies() >= CardRules.mergeCost(playerCard.getStars()),
                CardRules.winsNeeded(playerCard.getStars()) > 0
                        && playerCard.getWins() >= CardRules.winsNeeded(playerCard.getStars())
        );
    }

    public CardCatalog requireCatalog(Long id) {
        return catalog.findById(id).orElseThrow(() -> new BusinessException("Карта каталога не найдена."));
    }

    public String username(Long userId) {
        return users.findById(userId).map(UserAccount::getUsername).orElse("игрок");
    }

    private void refreshCardRating(PlayerCard playerCard, CardCatalog card) {
        int[] bonus = starBonus(playerCard.getStars());
        playerCard.setRating(CardRules.cardRating(
                card.getStrength() + bonus[0],
                card.getIntellect() + bonus[1],
                card.getDamage() + bonus[2],
                card.getDurability() + bonus[3],
                playerCard.getStars(),
                playerCard.getWins()
        ));
    }

    private static int[] starBonus(int stars) {
        int extra = Math.max(0, stars - 1);
        return new int[] {extra, extra, extra, extra * 2};
    }

    public record SkillLine(
            int slot,
            String name,
            String skillType,
            int power,
            int durationTurns,
            String description,
            String effect,
            boolean open
    ) {
    }

    public record CardView(
            Long playerCardId,
            Long catalogId,
            String code,
            String name,
            String raceCode,
            String raceName,
            String description,
            String rarity,
            String rarityLabel,
            int strength,
            int intellect,
            int damage,
            int durability,
            int accuracy,
            int missChance,
            int stars,
            int copies,
            int wins,
            int rating,
            String imagePrompt,
            String imageFile,
            String imageUrl,
            List<SkillLine> skills,
            int mergeCost,
            int winsNeeded,
            String mergeCostText,
            String winsNeededText,
            int openSkills,
            boolean canMerge,
            boolean canTrain
    ) {
    }
}
