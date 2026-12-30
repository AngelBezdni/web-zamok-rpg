package ru.mvp.rpgsite.world;

import java.security.Principal;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.cards.CardBattle;
import ru.mvp.rpgsite.cards.CardBattleRepository;
import ru.mvp.rpgsite.cards.CardBattleService;
import ru.mvp.rpgsite.cards.CardCombo;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.cards.CardMatchService;
import ru.mvp.rpgsite.cards.CardOrderService;
import ru.mvp.rpgsite.cards.CardReward;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.cards.PlayerCard;
import ru.mvp.rpgsite.cards.PlayerCardRating;
import ru.mvp.rpgsite.cards.SpellService;
import ru.mvp.rpgsite.payment.PaymentService;
import ru.mvp.rpgsite.user.UserAccount;

@RestController
@RequestMapping("/api/v1/world")
public class WorldGameController {

    private final WorldUsers users;
    private final CardGameService game;
    private final SpellService spells;
    private final CardMatchService matches;
    private final CardBattleService battles;
    private final CardBattleRepository battleRepo;
    private final CardOrderService orders;
    private final PaymentService payments;

    public WorldGameController(
            WorldUsers users,
            CardGameService game,
            SpellService spells,
            CardMatchService matches,
            CardBattleService battles,
            CardBattleRepository battleRepo,
            CardOrderService orders,
            PaymentService payments
    ) {
        this.users = users;
        this.game = game;
        this.spells = spells;
        this.matches = matches;
        this.battles = battles;
        this.battleRepo = battleRepo;
        this.orders = orders;
        this.payments = payments;
    }

    @GetMapping("/me")
    public Map<String, Object> me(Principal principal) {
        UserAccount user = users.requireUser(principal);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("username", user.getUsername());
        body.put("cardGameAccess", game.hasAccess(user));
        body.put("needsFill", game.hasAccess(user) && game.needsCardFill(user.getId()));
        body.put("cardsNeeded", game.hasAccess(user) ? game.cardsNeeded(user.getId()) : CardRules.DECK_SIZE);
        body.put("collectionSize", game.collectionSize(user.getId()));
        body.put("deckReady", game.hasSavedDeck(user.getId()));
        PlayerCardRating rating = game.hasAccess(user) ? game.ensureRating(user.getId()) : null;
        body.put("rating", rating == null ? 1000 : rating.getRating());
        body.put("wins", rating == null ? 0 : rating.getWins());
        body.put("losses", rating == null ? 0 : rating.getLosses());
        CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
        body.put("activePublicId", active == null ? null : active.getPublicId());
        CardReward pending = game.hasAccess(user) ? battles.pendingDrop(user.getId()) : null;
        String pendingDropId = null;
        if (pending != null) {
            pendingDropId = battleRepo.findById(pending.getBattleId()).map(CardBattle::getPublicId).orElse(null);
        }
        body.put("pendingDropId", pendingDropId);
        body.put("heroCardId", game.mainHeroCardId(user.getId()));
        if (!game.hasAccess(user)) {
            body.put("products", payments.cardGameCatalog());
        }
        return body;
    }

    @GetMapping("/collection")
    public Map<String, Object> collection(Principal principal) {
        UserAccount user = users.requireGame(principal);
        spells.ensureLoadout(user.getId());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("needsFill", game.needsCardFill(user.getId()));
        body.put("cardsNeeded", game.cardsNeeded(user.getId()));
        body.put("cards", game.collection(user.getId()).stream().map(this::cardJson).toList());
        body.put("races", game.races());
        body.put("raceHint", game.raceHint());
        body.put("classes", CardRules.classes());
        body.put("rarities", CardRules.rarities());
        return body;
    }

    @GetMapping("/races")
    public Map<String, Object> races(Principal principal) {
        users.requireGame(principal);
        return game.raceHint();
    }

    @GetMapping("/cards/{id}")
    public Map<String, Object> card(Principal principal, @PathVariable Long id) {
        UserAccount user = users.requireGame(principal);
        game.ensureHero(user.getId());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("card", cardJson(game.requireOwnCard(user.getId(), id)));
        body.put("heroTree", game.heroTree(user.getId(), id));
        body.put("previewHeroSkills", game.previewHeroSkills(user.getId(), id));
        return body;
    }

    @PostMapping("/cards/{id}/merge")
    public Map<String, Object> merge(Principal principal, @PathVariable Long id) {
        UserAccount user = users.requireGame(principal);
        game.merge(user, id);
        return card(principal, id);
    }

    @PostMapping("/cards/{id}/train")
    public Map<String, Object> train(Principal principal, @PathVariable Long id) {
        UserAccount user = users.requireGame(principal);
        game.train(user, id);
        return card(principal, id);
    }

    @PostMapping("/cards/{id}/convert")
    public Map<String, Object> convert(Principal principal, @PathVariable Long id) {
        UserAccount user = users.requireGame(principal);
        game.convertCopy(user, id);
        return card(principal, id);
    }

    @GetMapping("/hero")
    public Map<String, Object> hero(Principal principal) {
        UserAccount user = users.requireGame(principal);
        Long heroCardId = game.mainHeroCardId(user.getId());
        if (heroCardId == null) {
            throw new WorldForbiddenException("Соберите колоду, чтобы назначить главного героя.");
        }
        return card(principal, heroCardId);
    }

    @PostMapping("/hero/upgrade")
    public Map<String, Object> upgradeHero(Principal principal, @RequestBody HeroUpgradeRequest body) {
        UserAccount user = users.requireGame(principal);
        Long heroCardId = body.cardId() != null ? body.cardId() : game.mainHeroCardId(user.getId());
        game.upgradeHero(user, heroCardId, body.branch());
        return card(principal, heroCardId);
    }

    @GetMapping("/draft")
    public Map<String, Object> draft(Principal principal) {
        UserAccount user = users.requireGame(principal);
        List<CardGameService.DraftCard> offer = game.starterOffer(user);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("offer", offer.stream().map(this::draftJson).toList());
        body.put("openedCount", offer.stream().filter(CardGameService.DraftCard::opened).count());
        body.put("cardsNeeded", game.cardsNeeded(user.getId()));
        body.put("refill", game.hasCollection(user.getId()));
        return body;
    }

    @PostMapping("/draft/open")
    public Map<String, Object> openDraft(Principal principal, @RequestBody SlotRequest body) {
        UserAccount user = users.requireGame(principal);
        boolean taken = game.openStarterCard(user, body.slot());
        if (taken) {
            spells.ensureLoadout(user.getId());
        }
        if (game.needsCardFill(user.getId())) {
            Map<String, Object> next = draft(principal);
            next.put("taken", taken);
            return next;
        }
        Map<String, Object> done = new LinkedHashMap<>();
        done.put("taken", true);
        done.put("needsFill", false);
        done.put("deck", deck(principal));
        return done;
    }

    @GetMapping("/deck")
    public Map<String, Object> deck(Principal principal) {
        UserAccount user = users.requireGame(principal);
        if (game.needsCardFill(user.getId())) {
            return draft(principal);
        }
        spells.ensureLoadout(user.getId());
        List<CardGameService.CardView> deck = game.deck(user.getId());
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("collection", game.collection(user.getId()).stream().map(this::cardJson).toList());
        body.put("deck", deck.stream().map(this::cardJson).toList());
        body.put("spells", spells.collection(user.getId()).stream().map(this::spellJson).toList());
        body.put("spellDeck", spells.deck(user.getId()).stream().map(this::spellJson).toList());
        body.put("comboLines", comboLines(deck));
        return body;
    }

    @PutMapping("/deck")
    public Map<String, Object> saveDeck(Principal principal, @RequestBody DeckRequest body) {
        UserAccount user = users.requireGame(principal);
        game.saveDeck(user, body.cardIds());
        spells.saveDeck(user, body.spellIds());
        return deck(principal);
    }

    @GetMapping("/rating")
    public Map<String, Object> rating(Principal principal) {
        UserAccount user = users.requireGame(principal);
        List<Map<String, Object>> players = new ArrayList<>();
        for (PlayerCardRating row : game.ratingTable()) {
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("username", game.username(row.getUserId()));
            item.put("rating", row.getRating());
            item.put("wins", row.getWins());
            item.put("losses", row.getLosses());
            item.put("me", row.getUserId().equals(user.getId()));
            players.add(item);
        }
        List<Map<String, Object>> cards = new ArrayList<>();
        for (PlayerCard card : game.topCards()) {
            CardGameService.CardView view = game.view(card);
            Map<String, Object> item = new LinkedHashMap<>();
            item.put("username", game.username(card.getUserId()));
            item.put("name", view.name());
            item.put("raceName", view.raceName());
            item.put("stars", view.stars());
            item.put("rating", view.rating());
            cards.add(item);
        }
        return Map.of("players", players, "cards", cards);
    }

    @GetMapping("/orders")
    public Map<String, Object> orders(Principal principal) {
        UserAccount user = users.requireGame(principal);
        return Map.of("orders", orders.mine(user.getId()));
    }

    @PostMapping("/orders/character")
    public Map<String, Object> orderCharacter(Principal principal, @RequestBody CardOrderService.CharacterForm form) {
        UserAccount user = users.requireGame(principal);
        orders.submitCharacter(user, form);
        return orders(principal);
    }

    @PostMapping("/orders/spell")
    public Map<String, Object> orderSpell(Principal principal, @RequestBody CardOrderService.SpellForm form) {
        UserAccount user = users.requireGame(principal);
        orders.submitSpell(user, form);
        return orders(principal);
    }

    @GetMapping("/lobby")
    public Map<String, Object> lobby(Principal principal) {
        UserAccount user = users.requireGame(principal);
        spells.ensureLoadout(user.getId());
        Map<String, Object> body = new LinkedHashMap<>();
        CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
        body.put("activePublicId", active == null ? null : active.getPublicId());
        body.put("queued", matches.queued(user.getId()));
        body.put("deckReady", game.hasSavedDeck(user.getId()));
        body.put("neighbors", matches.neighbors(user));
        body.put("incoming", matches.incoming(user));
        List<CardGameService.CardView> deck = game.deck(user.getId());
        body.put("deck", deck.stream().map(this::cardJson).toList());
        body.put("comboLines", comboLines(deck));
        PlayerCardRating rating = game.ensureRating(user.getId());
        body.put("rating", rating.getRating());
        return body;
    }

    @PostMapping("/lobby/practice")
    public Map<String, Object> practice(Principal principal) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = matches.startPractice(user);
        return Map.of("publicId", battle.getPublicId());
    }

    @PostMapping("/lobby/find")
    public Map<String, Object> find(Principal principal) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = matches.findMatch(user);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("publicId", battle == null ? null : battle.getPublicId());
        body.put("queued", battle == null);
        return body;
    }

    @PostMapping("/lobby/challenge")
    public Map<String, Object> challenge(Principal principal, @RequestBody ChallengeRequest body) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = matches.challenge(user, body.targetId());
        Map<String, Object> result = new LinkedHashMap<>();
        result.put("publicId", battle == null ? null : battle.getPublicId());
        result.put("queued", battle == null);
        return result;
    }

    @PostMapping("/lobby/accept")
    public Map<String, Object> accept(Principal principal, @RequestBody AcceptRequest body) {
        UserAccount user = users.requireGame(principal);
        CardBattle battle = matches.accept(user, body.challengerId());
        return Map.of("publicId", battle.getPublicId());
    }

    @PostMapping("/lobby/leave")
    public Map<String, Object> leave(Principal principal) {
        UserAccount user = users.requireUser(principal);
        matches.leaveQueue(user);
        return Map.of("queued", false);
    }

    private Map<String, Object> cardJson(CardGameService.CardView card) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("playerCardId", card.playerCardId());
        body.put("catalogId", card.catalogId());
        body.put("code", card.code());
        body.put("name", card.name());
        body.put("raceCode", card.raceCode());
        body.put("raceName", card.raceName());
        body.put("classCode", card.classCode());
        body.put("className", card.className());
        body.put("classBonus", card.classBonus());
        body.put("description", card.description());
        body.put("rarity", card.rarity());
        body.put("rarityLabel", card.rarityLabel());
        body.put("strength", card.strength());
        body.put("intellect", card.intellect());
        body.put("damage", card.damage());
        body.put("durability", card.durability());
        body.put("endurance", card.endurance());
        body.put("attackMin", card.attackMin());
        body.put("attackMax", card.attackMax());
        body.put("startMana", card.startMana());
        body.put("accuracy", card.accuracy());
        body.put("stars", card.stars());
        body.put("copies", card.copies());
        body.put("wins", card.wins());
        body.put("experience", card.experience());
        body.put("xpToNext", card.xpToNext());
        body.put("rating", card.rating());
        body.put("imageFile", card.imageFile());
        body.put("imageUrl", card.imageUrl());
        body.put("assetKey", card.imageFile());
        body.put("skills", card.skills().stream().map(this::skillJson).toList());
        body.put("mainHero", card.mainHero());
        body.put("heroSkills", card.heroSkills().stream().map(this::skillJson).toList());
        body.put("mergeCost", card.mergeCost());
        body.put("winsNeeded", card.winsNeeded());
        body.put("canMerge", card.canMerge());
        body.put("canTrain", card.canTrain());
        body.put("canConvert", card.canConvert());
        return body;
    }

    private Map<String, Object> skillJson(CardGameService.SkillLine skill) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("slot", skill.slot());
        body.put("name", skill.name());
        body.put("skillType", skill.skillType());
        body.put("effectKind", skill.effectKind());
        body.put("power", skill.power());
        body.put("durationTurns", skill.durationTurns());
        body.put("manaCost", skill.manaCost());
        body.put("description", skill.description());
        body.put("effect", skill.effect());
        body.put("brief", skill.brief());
        body.put("open", skill.open());
        body.put("imageUrl", skill.imageUrl());
        body.put("assetKey", WorldAssets.keyFromUrl(skill.imageUrl()));
        return body;
    }

    private Map<String, Object> draftJson(CardGameService.DraftCard card) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("slot", card.slot());
        body.put("catalogId", card.catalogId());
        body.put("name", card.name());
        body.put("raceCode", card.raceCode());
        body.put("raceName", card.raceName());
        body.put("className", card.className());
        body.put("rarity", card.rarity());
        body.put("rarityLabel", card.rarityLabel());
        body.put("imageUrl", card.imageUrl());
        body.put("assetKey", WorldAssets.keyFromUrl(card.imageUrl()));
        body.put("opened", card.opened());
        return body;
    }

    private Map<String, Object> spellJson(SpellService.SpellView spell) {
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("playerSpellId", spell.playerSpellId());
        body.put("spellId", spell.spellId());
        body.put("code", spell.code());
        body.put("name", spell.name());
        body.put("description", spell.description());
        body.put("spellType", spell.spellType());
        body.put("power", spell.power());
        body.put("durationTurns", spell.durationTurns());
        body.put("manaCost", spell.manaCost());
        body.put("rarity", spell.rarity());
        body.put("rarityLabel", spell.rarityLabel());
        body.put("copies", spell.copies());
        String file = spell.code() == null ? null : "spells/" + spell.code().toLowerCase() + ".png";
        body.put("assetKey", file);
        return body;
    }

    private List<String> comboLines(List<CardGameService.CardView> deck) {
        if (deck == null || deck.isEmpty()) {
            return List.of();
        }
        return CardCombo.evaluate(
                deck.stream().map(CardGameService.CardView::raceCode).toList(),
                deck.stream().map(CardGameService.CardView::raceName).toList()
        ).lines();
    }

    public record HeroUpgradeRequest(Long cardId, String branch) {
    }

    public record SlotRequest(int slot) {
    }

    public record DeckRequest(List<Long> cardIds, List<Long> spellIds) {
    }

    public record ChallengeRequest(Long targetId) {
    }

    public record AcceptRequest(Long challengerId) {
    }
}
