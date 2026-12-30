package ru.mvp.rpgsite.web;

import java.nio.file.Files;
import java.security.Principal;
import java.time.Duration;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.CacheControl;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.cards.BattleState;
import ru.mvp.rpgsite.cards.CardBattle;
import ru.mvp.rpgsite.cards.CardBattleRepository;
import ru.mvp.rpgsite.cards.CardBattleService;
import ru.mvp.rpgsite.cards.CardCombo;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.cards.CardImageStorage;
import ru.mvp.rpgsite.cards.CardMatchService;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.cards.CardReward;
import ru.mvp.rpgsite.cards.PlayerCardRating;
import ru.mvp.rpgsite.cards.SpellService;
import ru.mvp.rpgsite.cards.TrainingOpponent;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.payment.PaymentService;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class CardController {

    private final CardGameService game;
    private final CardMatchService matches;
    private final CardBattleService battles;
    private final CardBattleRepository battleRepo;
    private final CardImageStorage images;
    private final PaymentService payments;
    private final SpellService spells;

    public CardController(
            CardGameService game,
            CardMatchService matches,
            CardBattleService battles,
            CardBattleRepository battleRepo,
            CardImageStorage images,
            PaymentService payments,
            SpellService spells
    ) {
        this.game = game;
        this.matches = matches;
        this.battles = battles;
        this.battleRepo = battleRepo;
        this.images = images;
        this.payments = payments;
        this.spells = spells;
    }

    @GetMapping("/cards")
    public String cards(Principal principal, Model model) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            model.addAttribute("products", payments.cardGameCatalog());
            return "cards-buy";
        }
        game.ensureRating(user.getId());
        if (game.needsCardFill(user.getId())) {
            return "redirect:/cards/deck";
        }
        model.addAttribute("cards", game.collection(user.getId()));
        model.addAttribute("races", game.races());
        model.addAttribute("classes", CardRules.classes());
        model.addAttribute("rarities", CardRules.rarities());
        model.addAttribute("rating", game.ensureRating(user.getId()));
        model.addAttribute("hero", game.ensureHero(user.getId()));
        spells.ensureLoadout(user.getId());
        model.addAttribute("deckReady", game.hasSavedDeck(user.getId()));
        CardReward pending = battles.pendingDrop(user.getId());
        String pendingDropId = null;
        if (pending != null) {
            pendingDropId = battleRepo.findById(pending.getBattleId()).map(CardBattle::getPublicId).orElse(null);
        }
        model.addAttribute("pendingDropId", pendingDropId);
        model.addAttribute("raceHint", game.raceHint());
        return "cards";
    }

    @GetMapping("/cards/hero")
    public String hero(Principal principal, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (game.needsCardFill(user.getId())) {
                return "redirect:/cards/deck";
            }
            Long heroCardId = game.mainHeroCardId(user.getId());
            if (heroCardId == null) {
                redirect.addFlashAttribute("error", "Соберите колоду, чтобы назначить главного героя.");
                return "redirect:/cards/deck";
            }
            return "redirect:/cards/" + heroCardId + "?tab=tree";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/{id}/hero/upgrade")
    public String upgradeHero(
            Principal principal,
            @PathVariable Long id,
            @RequestParam String branch,
            RedirectAttributes redirect
    ) {
        try {
            game.upgradeHero(requireAccess(principal), id, branch);
            redirect.addFlashAttribute("message", "Ветка героя прокачана.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/" + id + "?tab=tree";
    }

    @PostMapping("/cards/draft/open")
    public String openDraft(Principal principal, @RequestParam int slot, RedirectAttributes redirect) {
        try {
            UserAccount starter = requireAccess(principal);
            boolean taken = game.openStarterCard(starter, slot);
            if (taken) {
                spells.ensureLoadout(starter.getId());
                redirect.addFlashAttribute("message", "Колода снова собрана до 5 карт. С собой можно взять до 10 заклинаний.");
            }
            return "redirect:/cards/deck";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/deck";
        }
    }

    @GetMapping("/cards/{id}")
    public String card(
            Principal principal,
            @PathVariable Long id,
            @RequestParam(required = false) String tab,
            Model model,
            RedirectAttributes redirect
    ) {
        String requestTab = tab;
        try {
            UserAccount user = requireAccess(principal);
            game.ensureHero(user.getId());
            model.addAttribute("card", game.requireOwnCard(user.getId(), id));
            model.addAttribute("heroTree", game.heroTree(user.getId(), id));
            model.addAttribute("previewHeroSkills", game.previewHeroSkills(user.getId(), id));
            model.addAttribute("tab", "tree".equals(requestTab) ? "tree" : "overview");
            model.addAttribute("raceHint", game.raceHint());
            return "cards-card";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/{id}/merge")
    public String merge(Principal principal, @PathVariable Long id, RedirectAttributes redirect) {
        try {
            game.merge(requireAccess(principal), id);
            redirect.addFlashAttribute("message", "Карты сложены. Звезда выросла, открылся следующий навык.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/" + id;
    }

    @PostMapping("/cards/{id}/train")
    public String train(Principal principal, @PathVariable Long id, RedirectAttributes redirect) {
        try {
            game.train(requireAccess(principal), id);
            redirect.addFlashAttribute("message", "Карта прокачана. Звезда выросла, открылся следующий навык.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/" + id;
    }

    @PostMapping("/cards/{id}/convert")
    public String convert(Principal principal, @PathVariable Long id, RedirectAttributes redirect) {
        try {
            game.convertCopy(requireAccess(principal), id);
            redirect.addFlashAttribute("message", "Лишняя копия преобразована в 500 опыта.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/" + id;
    }

    @GetMapping("/cards/deck")
    public String deck(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (game.needsCardFill(user.getId())) {
                List<CardGameService.DraftCard> offer = game.starterOffer(user);
                model.addAttribute("offer", offer);
                model.addAttribute("openedCount", offer.stream().filter(CardGameService.DraftCard::opened).count());
                model.addAttribute("cardsNeeded", game.cardsNeeded(user.getId()));
                model.addAttribute("refill", game.hasCollection(user.getId()));
                return "cards-draft";
            }
            spells.ensureLoadout(user.getId());
            List<CardGameService.CardView> deck = game.deck(user.getId());
            model.addAttribute("collection", game.collection(user.getId()));
            model.addAttribute("deck", deck);
            model.addAttribute("spells", spells.collection(user.getId()));
            model.addAttribute("spellDeck", spells.deck(user.getId()));
            model.addAttribute("comboLines", comboLines(deck));
            model.addAttribute("raceHint", game.raceHint());
            return "cards-deck";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("offer", List.of());
            model.addAttribute("openedCount", 0);
            model.addAttribute("cardsNeeded", CardRules.DECK_SIZE);
            model.addAttribute("refill", false);
            return "cards-draft";
        }
    }

    @PostMapping("/cards/deck")
    public String saveDeck(
            Principal principal,
            @RequestParam List<Long> cardIds,
            @RequestParam(required = false) List<Long> spellIds,
            RedirectAttributes redirect
    ) {
        try {
            UserAccount user = requireAccess(principal);
            game.saveDeck(user, cardIds);
            spells.saveDeck(user, spellIds);
            redirect.addFlashAttribute("message", "Колода сохранена: 5 героев и до 10 заклинаний. Первая карта стала главным героем.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/deck";
    }

    @GetMapping("/cards/battle")
    public String battleDeck(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (game.needsCardFill(user.getId())) {
                return "redirect:/cards/deck";
            }
            CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
            model.addAttribute("activeBattleId", active == null ? null : active.getPublicId());
            spells.ensureLoadout(user.getId());
            List<CardGameService.CardView> deck = game.deck(user.getId());
            model.addAttribute("collection", game.collection(user.getId()));
            model.addAttribute("deck", deck);
            model.addAttribute("spells", spells.collection(user.getId()));
            model.addAttribute("spellDeck", spells.deck(user.getId()));
            model.addAttribute("deckReady", game.hasSavedDeck(user.getId()));
            model.addAttribute("comboLines", comboLines(deck));
            return "cards-battle";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/battle/deck")
    public String saveBattleDeck(
            Principal principal,
            @RequestParam List<Long> cardIds,
            @RequestParam(required = false) List<Long> spellIds,
            RedirectAttributes redirect
    ) {
        try {
            UserAccount user = requireAccess(principal);
            game.saveDeck(user, cardIds);
            spells.saveDeck(user, spellIds);
            redirect.addFlashAttribute("message", "Колода собрана: 5 героев и до 10 заклинаний. Можно искать соперника.");
            return "redirect:/cards/battle/lobby";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/battle";
        }
    }

    @GetMapping("/cards/battle/lobby")
    public String battleLobby(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            spells.ensureLoadout(user.getId());
            if (!game.hasSavedDeck(user.getId())) {
                redirect.addFlashAttribute("error", "Сначала соберите колоду из 5 героев.");
                return "redirect:/cards/battle";
            }
            CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
            model.addAttribute("activeBattleId", active == null ? null : active.getPublicId());
            model.addAttribute("neighbors", matches.neighbors(user));
            model.addAttribute("incoming", matches.incoming(user));
            model.addAttribute("queued", matches.queued(user.getId()));
            List<CardGameService.CardView> deck = game.deck(user.getId());
            model.addAttribute("deckReady", true);
            model.addAttribute("deck", deck);
            model.addAttribute("comboLines", comboLines(deck));
            model.addAttribute("rating", game.ensureRating(user.getId()));
            return "cards-battle-lobby";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/battle/practice")
    public String practice(Principal principal, RedirectAttributes redirect) {
        try {
            CardBattle battle = matches.startPractice(requireAccess(principal));
            return "redirect:/cards/battle/" + battle.getPublicId();
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/battle/lobby";
        }
    }

    @PostMapping("/cards/battle/find")
    public String find(Principal principal, RedirectAttributes redirect) {
        try {
            CardBattle battle = matches.findMatch(requireAccess(principal));
            if (battle != null) {
                return "redirect:/cards/battle/" + battle.getPublicId();
            }
            redirect.addFlashAttribute("message", "Вы в очереди. Соперник ищется среди ближайших 50 сверху и 50 снизу.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/battle/lobby";
    }

    @PostMapping("/cards/battle/challenge")
    public String challenge(Principal principal, @RequestParam Long targetId, RedirectAttributes redirect) {
        try {
            CardBattle battle = matches.challenge(requireAccess(principal), targetId);
            if (battle != null) {
                return "redirect:/cards/battle/" + battle.getPublicId();
            }
            redirect.addFlashAttribute("message", "Вызов отправлен. Бой начнётся, когда соперник примет его.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/battle/lobby";
    }

    @PostMapping("/cards/battle/accept")
    public String accept(Principal principal, @RequestParam Long challengerId, RedirectAttributes redirect) {
        try {
            CardBattle battle = matches.accept(requireAccess(principal), challengerId);
            return "redirect:/cards/battle/" + battle.getPublicId();
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/battle/lobby";
        }
    }

    @PostMapping("/cards/battle/leave")
    public String leave(Principal principal, RedirectAttributes redirect) {
        matches.leaveQueue(game.requireUser(principal.getName()));
        redirect.addFlashAttribute("message", "Вы вышли из очереди.");
        return "redirect:/cards/battle/lobby";
    }

    @GetMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/drop")
    public String drop(Principal principal, @PathVariable String publicId, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.sync(user, publicId);
            if (!"FINISHED".equals(battle.getStatus())) {
                return "redirect:/cards/battle/" + publicId;
            }
            model.addAttribute("battle", battle);
            model.addAttribute("drop", battles.dropView(user, battle));
            model.addAttribute("winner", battle.getWinnerId() != null && battle.getWinnerId().equals(user.getId()));
            return "cards-battle-drop";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @GetMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}")
    public String battle(Principal principal, @PathVariable String publicId, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            CardBattle battle = battles.sync(user, publicId);
            BattleState state = battles.read(battle);
            BattleState.Side me = state.sideOf(user.getId());
            BattleState.Side enemy = state.opponentOf(user.getId());
            model.addAttribute("battle", battle);
            model.addAttribute("state", state);
            model.addAttribute("me", me);
            model.addAttribute("enemy", battles.hiddenSpells(enemy));
            model.addAttribute("myHero", me.hero());
            model.addAttribute("enemyHero", enemy.hero());
            model.addAttribute("myTurn", "ACTIVE".equals(battle.getStatus()) && battle.getTurnUserId().equals(user.getId()));
            model.addAttribute("remainingMs", battles.remainingMs(battle));
            model.addAttribute("turnSeconds", ru.mvp.rpgsite.cards.CardRules.TURN_SECONDS);
            model.addAttribute("chat", battles.chatOf(battle.getId()));
            model.addAttribute("drop", battles.dropView(user, battle));
            model.addAttribute("phase", state.phase);
            model.addAttribute("pending", battles.visiblePending(state, user.getId()));
            model.addAttribute("lastClash", state.lastClash);
            model.addAttribute("raceHint", game.raceHint());
            return "cards-battle-play";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/battle/lobby";
        }
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/act")
    public String act(
            Principal principal,
            @PathVariable String publicId,
            @RequestParam int actorSlot,
            @RequestParam String action,
            @RequestParam int skillSlot,
            @RequestParam String targetSide,
            @RequestParam int targetSlot,
            RedirectAttributes redirect
    ) {
        try {
            battles.act(requireAccess(principal), publicId, actorSlot, action, skillSlot, targetSide, targetSlot);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/battle/" + publicId;
    }

    @PostMapping("/cards/battle/{publicId:[0-9a-fA-F-]{36}}/surrender")
    public String surrender(Principal principal, @PathVariable String publicId, RedirectAttributes redirect) {
        try {
            battles.surrender(requireAccess(principal), publicId);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/battle/" + publicId;
    }

    @GetMapping("/cards/rating")
    public String rating(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            requireAccess(principal);
            List<RatingRow> players = new ArrayList<>();
            for (PlayerCardRating rating : game.ratingTable()) {
                if (TrainingOpponent.USERNAME.equalsIgnoreCase(game.username(rating.getUserId()))) {
                    continue;
                }
                players.add(new RatingRow(game.username(rating.getUserId()), rating.getRating(), rating.getWins(), rating.getLosses()));
            }
            model.addAttribute("players", players);
            List<CardRatingRow> cards = new ArrayList<>();
            game.topCards().forEach(card -> {
                if (TrainingOpponent.USERNAME.equalsIgnoreCase(game.username(card.getUserId()))) {
                    return;
                }
                cards.add(new CardRatingRow(
                        game.username(card.getUserId()),
                        game.view(card).name(),
                        game.view(card).raceName(),
                        card.getStars(),
                        card.getRating()
                ));
            });
            model.addAttribute("cards", cards);
            return "cards-rating";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @GetMapping("/cards/images/card/{variant:wounded|dead}/{filename:.+}")
    public ResponseEntity<Resource> cardVariantImage(@PathVariable String variant, @PathVariable String filename) {
        return serveCardImage(images.variantFile(filename, variant));
    }

    @GetMapping("/cards/images/card/skills/{filename:.+}")
    public ResponseEntity<Resource> skillCardImage(@PathVariable String filename) {
        return serveCardImage("skills/" + filename);
    }

    @GetMapping("/cards/images/card/spells/{filename:.+}")
    public ResponseEntity<Resource> spellCardImage(@PathVariable String filename) {
        return serveCardImage("spells/" + filename);
    }

    @GetMapping("/cards/images/card/{filename:.+}")
    public ResponseEntity<Resource> cardImage(@PathVariable String filename) {
        return serveCardImage(filename);
    }

    @GetMapping("/cards/images/{variant:wounded|dead}/{filename:.+}")
    public ResponseEntity<Resource> variantImage(@PathVariable String variant, @PathVariable String filename) {
        return image(images.variantFile(filename, variant));
    }

    @GetMapping("/cards/images/battle/{filename:.+}")
    public ResponseEntity<Resource> battleSprite(@PathVariable String filename) {
        return image("battle/" + filename);
    }

    @GetMapping("/cards/images/{filename:.+}")
    public ResponseEntity<Resource> image(@PathVariable String filename) {
        return imageFile(filename, images.file(filename));
    }

    private ResponseEntity<Resource> serveCardImage(String relativeFile) {
        if (!images.exists(relativeFile)) {
            return ResponseEntity.notFound().build();
        }
        return imageFile(relativeFile, images.cardFile(relativeFile));
    }

    private ResponseEntity<Resource> imageFile(String filename, java.nio.file.Path path) {
        if (path == null || !images.exists(filename)) {
            return ResponseEntity.notFound().build();
        }
        String lower = filename.toLowerCase();
        MediaType type = lower.endsWith(".png") ? MediaType.IMAGE_PNG
                : lower.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        long modified = 0L;
        try {
            modified = Files.getLastModifiedTime(path).toMillis();
        } catch (java.io.IOException ignored) {
            modified = 0L;
        }
        return ResponseEntity.ok()
                .contentType(type)
                .cacheControl(CacheControl.maxAge(Duration.ofDays(7)).cachePublic())
                .lastModified(modified)
                .body(new FileSystemResource(path));
    }

    private UserAccount requireAccess(Principal principal) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        game.ensureRating(user.getId());
        return user;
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

    public record RatingRow(String username, int rating, int wins, int losses) {
    }

    public record CardRatingRow(String username, String name, String raceName, int stars, int rating) {
    }
}
