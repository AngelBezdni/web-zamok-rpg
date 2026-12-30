package ru.mvp.rpgsite.cards;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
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
    private final StarterDraftRepository drafts;
    private final CardRaceMatchupRepository matchups;
    private final Random random = new Random();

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
            CardImageStorage images,
            StarterDraftRepository drafts,
            CardRaceMatchupRepository matchups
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
        this.drafts = drafts;
        this.matchups = matchups;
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
    public PlayerHero upgradeHero(UserAccount user, Long playerCardId, String branch) {
        if (!HeroTree.BRANCHES.contains(branch)) {
            throw new BusinessException("Выберите ветку дерева героя.");
        }
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, user.getId())
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        PlayerHero hero = ensureHero(user.getId());
        int rank = HeroTree.rankOf(playerCard, branch);
        if (rank >= HeroTree.MAX_RANK) {
            throw new BusinessException("Эта ветка уже прокачана до конца.");
        }
        int cost = HeroTree.upgradeCost(rank);
        if (hero.getSkillPoints() < cost) {
            throw new BusinessException("Не хватает очков героя. Нужно " + cost + ".");
        }
        hero.setSkillPoints(hero.getSkillPoints() - cost);
        HeroTree.setRank(playerCard, branch, rank + 1);
        playerCards.save(playerCard);
        return heroes.save(hero);
    }

    @Transactional(readOnly = true)
    public Long mainHeroCardId(Long userId) {
        return deckCards.findByUserIdOrderBySlotAsc(userId).stream()
                .findFirst()
                .map(PlayerDeckCard::getPlayerCardId)
                .orElse(null);
    }

    @Transactional(readOnly = true)
    public HeroTreeView heroTree(Long userId, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, userId)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        CardCatalog card = catalog.findById(playerCard.getCatalogId())
                .orElseThrow(() -> new BusinessException("Карта каталога не найдена."));
        PlayerHero hero = heroes.findById(userId).orElse(null);
        HeroTree.Tree tree = HeroTree.tree(card.getCode());
        List<HeroBranchView> branches = new ArrayList<>();
        for (HeroTree.Branch branch : tree.branches()) {
            int rank = HeroTree.rankOf(playerCard, branch.code());
            int nextCost = rank >= HeroTree.MAX_RANK ? 0 : HeroTree.upgradeCost(rank);
            List<HeroNodeView> nodes = new ArrayList<>();
            for (HeroTree.Node node : branch.nodes()) {
                nodes.add(new HeroNodeView(
                        node.rank(),
                        node.title(),
                        node.text(),
                        rank >= node.rank(),
                        rank + 1 == node.rank()
                ));
            }
            branches.add(new HeroBranchView(branch.code(), branch.name(), rank, nextCost, nodes));
        }
        return new HeroTreeView(
                card.getName(),
                isMainHero(playerCard),
                hero == null ? 0 : hero.getSkillPoints(),
                branches
        );
    }

    @Transactional(readOnly = true)
    public List<SkillLine> previewHeroSkills(Long userId, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, userId)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        CardView view = view(playerCard);
        CardCatalog card = catalog.findById(playerCard.getCatalogId())
                .orElseThrow(() -> new BusinessException("Карта каталога не найдена."));
        return heroSkills(
                playerCard,
                card.getRaceCode(),
                card.getCode(),
                view.strength(),
                view.intellect(),
                view.damage(),
                advantageRaces(card.getRaceCode()),
                threatenedBy(card.getRaceCode())
        );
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

    @Transactional(readOnly = true)
    public long collectionSize(Long userId) {
        return playerCards.countByUserId(userId);
    }

    @Transactional(readOnly = true)
    public boolean needsCardFill(Long userId) {
        return collectionSize(userId) < CardRules.DECK_SIZE;
    }

    @Transactional(readOnly = true)
    public int cardsNeeded(Long userId) {
        return (int) Math.max(0, CardRules.DECK_SIZE - collectionSize(userId));
    }

    public static final int STARTER_OFFER = 20;

    @Transactional
    public List<DraftCard> starterOffer(UserAccount user) {
        if (!hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        if (!needsCardFill(user.getId())) {
            throw new BusinessException("Стартовые карты уже выбраны.");
        }
        StarterDraft draft = drafts.findById(user.getId()).orElseGet(() -> createDraft(user.getId()));
        List<Long> opened = parseIds(draft.getOpenedIds());
        List<DraftCard> offer = new ArrayList<>();
        int slot = 0;
        for (Long catalogId : parseIds(draft.getCatalogIds())) {
            CardCatalog card = catalog.findById(catalogId).orElse(null);
            if (card == null) {
                continue;
            }
            boolean revealed = opened.contains(card.getId());
            String imageUrl = revealed ? images.displayUrl(card.getImageFile()) : null;
            offer.add(new DraftCard(
                    slot++,
                    revealed ? card.getId() : null,
                    revealed ? card.getName() : null,
                    revealed ? card.getRaceCode() : null,
                    revealed ? CardRules.raceName(card.getRaceCode()) : null,
                    revealed ? CardRules.classLabel(card.getClassCode()) : null,
                    revealed ? card.getRarity() : null,
                    revealed ? CardRules.rarityLabel(card.getRarity()) : null,
                    imageUrl,
                    revealed
            ));
        }
        if (offer.size() < cardsNeeded(user.getId())) {
            throw new BusinessException("В пуле выпадения не хватает карт, чтобы добрать колоду до 5.");
        }
        return offer;
    }

    @Transactional
    public boolean openStarterCard(UserAccount user, int slot) {
        if (!hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        int needed = cardsNeeded(user.getId());
        if (needed <= 0) {
            throw new BusinessException("Стартовые карты уже выбраны.");
        }
        StarterDraft draft = drafts.findById(user.getId())
                .orElseThrow(() -> new BusinessException("Сначала откройте колоду и получите закрытые карты."));
        List<Long> offered = parseIds(draft.getCatalogIds());
        if (slot < 0 || slot >= offered.size()) {
            throw new BusinessException("Такой закрытой карты нет.");
        }
        List<Long> opened = parseIds(draft.getOpenedIds());
        Long catalogId = offered.get(slot);
        if (opened.contains(catalogId)) {
            return false;
        }
        if (opened.size() >= needed) {
            throw new BusinessException("Можно открыть только " + needed + " карт. Эти карты вы забираете.");
        }
        opened.add(catalogId);
        draft.setOpenedIds(opened.stream().map(String::valueOf).reduce((a, b) -> a + "," + b).orElse(""));
        drafts.save(draft);
        if (opened.size() == needed) {
            pickStarter(user, opened);
            return true;
        }
        return false;
    }

    @Transactional
    public void pickStarter(UserAccount user, List<Long> catalogIds) {
        if (!hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        int needed = cardsNeeded(user.getId());
        if (needed <= 0) {
            throw new BusinessException("Стартовые карты уже выбраны.");
        }
        if (catalogIds == null || catalogIds.size() != needed) {
            throw new BusinessException("Выберите ровно " + needed + " карт.");
        }
        StarterDraft draft = drafts.findById(user.getId())
                .orElseThrow(() -> new BusinessException("Сначала откройте колоду и получите закрытые карты."));
        List<Long> offered = parseIds(draft.getCatalogIds());
        Map<Long, Boolean> unique = new LinkedHashMap<>();
        List<Long> ownedIds = survivingDeckIds(user.getId());
        boolean fresh = ownedIds.isEmpty();
        ensureRating(user.getId());
        for (Long catalogId : catalogIds) {
            if (catalogId == null || unique.put(catalogId, Boolean.TRUE) != null) {
                throw new BusinessException("Карты в стартовом выборе не должны повторяться.");
            }
            if (!offered.contains(catalogId)) {
                throw new BusinessException("Можно взять только карты из своего стартового набора.");
            }
            if (!fresh && ownsCatalog(user.getId(), catalogId)) {
                throw new BusinessException("Эта карта уже есть в коллекции.");
            }
            CardCatalog card = catalog.findById(catalogId)
                    .orElseThrow(() -> new BusinessException("Карта не найдена."));
            Long ownedId = grantCard(user.getId(), card).getId();
            if (!ownedIds.contains(ownedId)) {
                ownedIds.add(ownedId);
            }
        }
        if (ownedIds.size() < CardRules.DECK_SIZE) {
            throw new BusinessException("После добора в коллекции всё ещё меньше 5 карт.");
        }
        saveDeck(user, ownedIds.subList(0, CardRules.DECK_SIZE));
        ensureHero(user.getId());
        drafts.delete(draft);
    }

    private List<Long> survivingDeckIds(Long userId) {
        List<Long> ids = new ArrayList<>();
        Long heroId = mainHeroCardId(userId);
        if (heroId != null && playerCards.findByIdAndUserId(heroId, userId).isPresent()) {
            ids.add(heroId);
        }
        for (PlayerCard card : playerCards.findByUserIdOrderByIdAsc(userId)) {
            if (!ids.contains(card.getId())) {
                ids.add(card.getId());
            }
        }
        return ids;
    }

    private StarterDraft createDraft(Long userId) {
        int needed = cardsNeeded(userId);
        List<CardCatalog> pool = new ArrayList<>(catalog.findByActiveTrueAndDropEnabledTrue());
        if (collectionSize(userId) > 0) {
            pool.removeIf(card -> ownsCatalog(userId, card.getId()));
        }
        int offerSize = Math.min(STARTER_OFFER, pool.size());
        if (collectionSize(userId) == 0 && pool.size() < STARTER_OFFER) {
            throw new BusinessException("Для старта нужно не меньше 20 карт с галочкой выпадения.");
        }
        if (offerSize < needed) {
            throw new BusinessException("В пуле выпадения не хватает карт, чтобы добрать колоду до 5.");
        }
        Collections.shuffle(pool, random);
        StarterDraft draft = new StarterDraft();
        draft.setUserId(userId);
        draft.setCatalogIds(pool.subList(0, offerSize).stream()
                .map(card -> String.valueOf(card.getId()))
                .reduce((a, b) -> a + "," + b)
                .orElse(""));
        draft.setOpenedIds("");
        return drafts.save(draft);
    }

    private List<Long> parseIds(String raw) {
        List<Long> ids = new ArrayList<>();
        if (raw == null || raw.isBlank()) {
            return ids;
        }
        for (String part : raw.split(",")) {
            if (!part.isBlank()) {
                ids.add(Long.parseLong(part.trim()));
            }
        }
        return ids;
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
    public boolean ownsCatalog(Long userId, Long catalogId) {
        return playerCards.findByUserIdAndCatalogId(userId, catalogId).isPresent();
    }

    @Transactional
    public PlayerCard addBattleExperience(Long playerCardId, int amount) {
        PlayerCard playerCard = playerCards.findById(playerCardId)
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        playerCard.setWins(playerCard.getWins() + 1);
        addExperience(playerCard, amount);
        return playerCard;
    }

    @Transactional
    public void convertCopy(UserAccount user, Long playerCardId) {
        PlayerCard playerCard = playerCards.findByIdAndUserId(playerCardId, user.getId())
                .orElseThrow(() -> new BusinessException("Карта не найдена."));
        convertOwnedCopy(playerCard);
    }

    @Transactional
    public void convertOwnedCopy(PlayerCard playerCard) {
        if (playerCard.getCopies() < 2) {
            throw new BusinessException("Преобразовать в опыт можно только лишнюю копию.");
        }
        playerCard.setCopies(playerCard.getCopies() - 1);
        addExperience(playerCard, CardRules.DUPLICATE_XP);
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

    private void addExperience(PlayerCard playerCard, int amount) {
        playerCard.setExperience(playerCard.getExperience() + Math.max(0, amount));
        while (playerCard.getStars() < 5) {
            int needed = CardRules.xpToNext(playerCard.getStars());
            if (needed < 0 || playerCard.getExperience() < needed) {
                break;
            }
            playerCard.setExperience(playerCard.getExperience() - needed);
            playerCard.setStars(playerCard.getStars() + 1);
        }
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

    public boolean hasHeroDeck(Long userId) {
        return hasSavedDeck(userId);
    }

    @Transactional
    public void buryFallenCard(Long userId, Long playerCardId) {
        if (userId == null || playerCardId == null) {
            return;
        }
        PlayerCard card = playerCards.findByIdAndUserId(playerCardId, userId).orElse(null);
        if (card == null) {
            return;
        }
        List<PlayerDeckCard> slots = deckCards.findByUserIdOrderBySlotAsc(userId);
        for (PlayerDeckCard slot : slots) {
            if (playerCardId.equals(slot.getPlayerCardId())) {
                deckCards.delete(slot);
            }
        }
        if (card.getCopies() > 1) {
            card.setCopies(card.getCopies() - 1);
            playerCards.save(card);
            return;
        }
        playerCards.delete(card);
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
        CardRules.CardClass cardClass = CardRules.cardClass(card.getClassCode());
        int stars = playerCard.getStars();
        int[] bonus = starBonus(stars);
        int strength = card.getStrength() + bonus[0] + cardClass.strength();
        int intellect = card.getIntellect() + bonus[1] + cardClass.intellect();
        int damage = card.getDamage() + bonus[2] + cardClass.damage();
        int durability = card.getDurability() + bonus[3] + cardClass.hp();
        int startMana = Math.min(CardRules.MAX_MANA, CardRules.START_MANA + cardClass.mana());
        int accuracy = CardRules.accuracy(intellect, cardClass.accuracy(), cardClass.speed());
        boolean mainHero = isMainHero(playerCard);
        List<String> preyRaces = advantageRaces(card.getRaceCode());
        List<String> toughRaces = threatenedBy(card.getRaceCode());
        List<SkillLine> heroSkillLines = mainHero
                ? heroSkills(playerCard, card.getRaceCode(), card.getCode(), strength, intellect, damage, preyRaces, toughRaces)
                : List.of();
        List<SkillLine> skillLines = new ArrayList<>();
        int attackPower = 0;
        for (CardSkill skill : skills.findByCatalogIdOrderBySlotAsc(card.getId())) {
            boolean open = skill.getSlot() <= CardRules.openSkills(stars);
            int power = open ? CardRules.skillPower(skill.getPower(), stars) : skill.getPower();
            String previewKind = skill.getEffectKind() == null || skill.getEffectKind().isBlank()
                    ? CardRules.effectKind(skill.getSkillType(), skill.getSlot())
                    : skill.getEffectKind();
            if ("ATTACK".equals(previewKind) && attackPower == 0) {
                attackPower = power;
            }
            String effectKind = skill.getEffectKind() == null || skill.getEffectKind().isBlank()
                    ? CardRules.effectKind(skill.getSkillType(), skill.getSlot())
                    : skill.getEffectKind();
            int manaCost = CardRules.skillManaCost(skill.getSkillType(), skill.getSlot(), power, skill.getManaCost());
            skillLines.add(new SkillLine(
                    skill.getSlot(),
                    skill.getName(),
                    skill.getSkillType(),
                    effectKind,
                    power,
                    skill.getDurationTurns(),
                    manaCost,
                    skill.getDescription(),
                    CardRules.skillEffect(
                            skill.getSkillType(),
                            effectKind,
                            power,
                            skill.getDurationTurns(),
                            strength,
                            intellect,
                            damage,
                            manaCost,
                            preyRaces,
                            toughRaces
                    ),
                    CardRules.skillBrief(
                            skill.getSkillType(),
                            effectKind,
                            power,
                            skill.getDurationTurns(),
                            strength,
                            intellect,
                            damage,
                            manaCost
                    ),
                    open,
                    skillImage(card.getRaceCode(), card.getCode(), skill.getSlot(), playerCard)
            ));
        }
        String imageUrl = images.displayUrl(card.getImageFile());
        int[] attackRange = CardRules.damageRange(strength, intellect, damage, attackPower, 0, 1.0);
        return new CardView(
                playerCard.getId(),
                card.getId(),
                card.getCode(),
                card.getName(),
                card.getRaceCode(),
                race == null ? card.getRaceCode() : race.getName(),
                cardClass.code(),
                cardClass.label(),
                CardRules.classBonusText(cardClass.code()),
                card.getDescription(),
                card.getRarity(),
                CardRules.rarityLabel(card.getRarity()),
                strength,
                intellect,
                damage,
                durability,
                startMana,
                accuracy,
                100 - accuracy,
                cardClass.speed(),
                cardClass.endurance(),
                attackRange[0],
                attackRange[1],
                playerCard.getStars(),
                playerCard.getCopies(),
                playerCard.getWins(),
                playerCard.getExperience(),
                CardRules.xpToNext(playerCard.getStars()),
                playerCard.getRating(),
                card.getImagePrompt(),
                card.getImageFile(),
                imageUrl,
                skillLines,
                mainHero,
                heroSkillLines,
                CardRules.mergeCost(playerCard.getStars()),
                CardRules.winsNeeded(playerCard.getStars()),
                CardRules.copiesWord(Math.max(0, CardRules.mergeCost(playerCard.getStars()))),
                CardRules.winsWord(Math.max(0, CardRules.winsNeeded(playerCard.getStars()))),
                CardRules.openSkills(stars),
                CardRules.mergeCost(playerCard.getStars()) > 0
                        && playerCard.getCopies() >= CardRules.mergeCost(playerCard.getStars()),
                CardRules.winsNeeded(playerCard.getStars()) > 0
                        && playerCard.getWins() >= CardRules.winsNeeded(playerCard.getStars()),
                playerCard.getCopies() > 1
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
        CardRules.CardClass cardClass = CardRules.cardClass(card.getClassCode());
        playerCard.setRating(CardRules.cardRating(
                card.getStrength() + bonus[0] + cardClass.strength(),
                card.getIntellect() + bonus[1] + cardClass.intellect(),
                card.getDamage() + bonus[2] + cardClass.damage(),
                card.getDurability() + bonus[3] + cardClass.hp(),
                playerCard.getStars(),
                playerCard.getWins()
        ));
    }

    private List<String> advantageRaces(String attacker) {
        List<String> races = new ArrayList<>();
        for (CardRaceMatchup row : matchups.findByAttackerCode(attacker)) {
            if (row.getDiceBonus() > 0) {
                races.add(row.getDefenderCode());
            }
        }
        races.sort(Comparator.comparingInt(CardRules::raceOrder));
        return races;
    }

    private List<String> threatenedBy(String defender) {
        List<String> races = new ArrayList<>();
        for (CardRaceMatchup row : matchups.findByDefenderCode(defender)) {
            if (row.getDiceBonus() > 0) {
                races.add(row.getAttackerCode());
            }
        }
        races.sort(Comparator.comparingInt(CardRules::raceOrder));
        return races;
    }

    @Transactional(readOnly = true)
    public Map<String, Object> raceHint() {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("diceBonus", CardRules.RACE_DICE_BONUS);
        body.put("text", CardRules.raceHintText());
        List<Map<String, String>> racesView = new ArrayList<>();
        for (CardRace race : races()) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("code", race.getCode());
            row.put("name", race.getName());
            racesView.add(row);
        }
        racesView.sort(Comparator.comparingInt(row -> CardRules.raceOrder(row.get("code"))));
        body.put("races", racesView);
        List<Map<String, String>> advantages = new ArrayList<>();
        for (CardRaceMatchup match : matchups.findByDiceBonusGreaterThan(0)) {
            Map<String, String> row = new LinkedHashMap<>();
            row.put("attacker", match.getAttackerCode());
            row.put("defender", match.getDefenderCode());
            row.put("attackerName", CardRules.raceName(match.getAttackerCode()));
            row.put("defenderName", CardRules.raceName(match.getDefenderCode()));
            advantages.add(row);
        }
        advantages.sort(Comparator
                .comparingInt((Map<String, String> row) -> CardRules.raceOrder(row.get("attacker")))
                .thenComparingInt(row -> CardRules.raceOrder(row.get("defender"))));
        body.put("advantages", advantages);
        body.put("cycles", List.of(
                List.of("VAMPIRE", "HUMAN", "WEREWOLF"),
                List.of("DEMON", "UNDEAD", "ELF"),
                List.of("ORC", "FAIRY", "GOLEM"),
                List.of("DRAGON", "KITSUNE", "ANGEL")
        ));
        return body;
    }

    private boolean isMainHero(PlayerCard playerCard) {
        return deckCards.findByUserIdOrderBySlotAsc(playerCard.getUserId()).stream()
                .findFirst()
                .map(slot -> playerCard.getId().equals(slot.getPlayerCardId()))
                .orElse(false);
    }

    private List<SkillLine> heroSkills(
            PlayerCard playerCard,
            String raceCode,
            String heroCode,
            int strength,
            int intellect,
            int damage,
            List<String> preyRaces,
            List<String> toughRaces
    ) {
        List<SkillLine> lines = new ArrayList<>();
        for (String branch : HeroTree.BRANCHES) {
            int rank = HeroTree.rankOf(playerCard, branch);
            HeroTree.SkillSpec skill = HeroTree.activeSkill(heroCode, branch, rank);
            if (skill != null) {
                lines.add(heroSkill(
                        HeroTree.slotOf(branch),
                        skill.name(),
                        skill.skillType(),
                        skill.effectKind(),
                        skill.power(),
                        skill.duration(),
                        CardRules.skillManaCost(skill.skillType(), HeroTree.slotOf(branch), skill.power(), skill.manaCost()),
                        strength,
                        intellect,
                        damage,
                        preyRaces,
                        toughRaces,
                        skillImage(raceCode, heroCode, HeroTree.slotOf(branch), playerCard)
                ));
            }
            String passive = HeroTree.passiveText(heroCode, branch, rank);
            if (passive != null) {
                lines.add(heroPassive(passive));
            }
        }
        return lines;
    }

    private SkillLine heroSkill(
            int slot,
            String name,
            String skillType,
            String effectKind,
            int power,
            int durationTurns,
            int manaCost,
            int strength,
            int intellect,
            int damage,
            List<String> preyRaces,
            List<String> toughRaces,
            String imageUrl
    ) {
        return new SkillLine(
                slot,
                name,
                skillType,
                effectKind,
                power,
                durationTurns,
                manaCost,
                name,
                CardRules.skillEffect(skillType, effectKind, power, durationTurns, strength, intellect, damage, manaCost, preyRaces, toughRaces),
                CardRules.skillBrief(skillType, effectKind, power, durationTurns, strength, intellect, damage, manaCost),
                true,
                imageUrl
        );
    }

    private SkillLine heroPassive(String text) {
        return new SkillLine(0, "Бонус героя", "PASSIVE", "PASSIVE", 0, 0, 0, text, text, text, true, null);
    }

    private String skillImage(String raceCode, String heroCode, int slot, PlayerCard playerCard) {
        return images.displayUrl(images.skillArtFile(
                raceCode,
                heroCode,
                slot,
                HeroTree.rankOf(playerCard, "BLADE"),
                HeroTree.rankOf(playerCard, "WARD"),
                HeroTree.rankOf(playerCard, "WILL")
        ));
    }

    private static int[] starBonus(int stars) {
        int extra = Math.max(0, stars - 1);
        return new int[] {extra, extra, extra, extra * 2};
    }

    public record HeroTreeView(
            String heroName,
            boolean active,
            int skillPoints,
            List<HeroBranchView> branches
    ) {
    }

    public record HeroBranchView(
            String code,
            String name,
            int rank,
            int nextCost,
            List<HeroNodeView> nodes
    ) {
    }

    public record HeroNodeView(
            int rank,
            String title,
            String text,
            boolean open,
            boolean next
    ) {
    }

    public record SkillLine(
            int slot,
            String name,
            String skillType,
            String effectKind,
            int power,
            int durationTurns,
            int manaCost,
            String description,
            String effect,
            String brief,
            boolean open,
            String imageUrl
    ) {
    }

    public record DraftCard(
            int slot,
            Long catalogId,
            String name,
            String raceCode,
            String raceName,
            String className,
            String rarity,
            String rarityLabel,
            String imageUrl,
            boolean opened
    ) {
    }

    public record CardView(
            Long playerCardId,
            Long catalogId,
            String code,
            String name,
            String raceCode,
            String raceName,
            String classCode,
            String className,
            String classBonus,
            String description,
            String rarity,
            String rarityLabel,
            int strength,
            int intellect,
            int damage,
            int durability,
            int startMana,
            int accuracy,
            int missChance,
            int speed,
            int endurance,
            int attackMin,
            int attackMax,
            int stars,
            int copies,
            int wins,
            int experience,
            int xpToNext,
            int rating,
            String imagePrompt,
            String imageFile,
            String imageUrl,
            List<SkillLine> skills,
            boolean mainHero,
            List<SkillLine> heroSkills,
            int mergeCost,
            int winsNeeded,
            String mergeCostText,
            String winsNeededText,
            int openSkills,
            boolean canMerge,
            boolean canTrain,
            boolean canConvert
    ) {
    }
}
