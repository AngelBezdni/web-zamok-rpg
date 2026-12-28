package ru.mvp.rpgsite.web;

import java.security.Principal;
import java.util.ArrayList;
import java.util.List;
import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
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
import ru.mvp.rpgsite.cards.CardReward;
import ru.mvp.rpgsite.cards.PlayerCardRating;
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

    public CardController(
            CardGameService game,
            CardMatchService matches,
            CardBattleService battles,
            CardBattleRepository battleRepo,
            CardImageStorage images,
            PaymentService payments
    ) {
        this.game = game;
        this.matches = matches;
        this.battles = battles;
        this.battleRepo = battleRepo;
        this.images = images;
        this.payments = payments;
    }

    @GetMapping("/cards")
    public String cards(Principal principal, Model model) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            model.addAttribute("products", payments.cardGameCatalog());
            return "cards-buy";
        }
        game.ensureRating(user.getId());
        if (!game.hasCollection(user.getId())) {
            model.addAttribute("races", game.races());
            return "cards-start";
        }
        model.addAttribute("cards", game.collection(user.getId()));
        model.addAttribute("rating", game.ensureRating(user.getId()));
        model.addAttribute("hero", game.ensureHero(user.getId()));
        model.addAttribute("deckReady", game.hasSavedDeck(user.getId()));
        return "cards";
    }

    @GetMapping("/cards/hero")
    public String hero(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (!game.hasCollection(user.getId())) {
                return "redirect:/cards";
            }
            List<CardGameService.CardView> deck = game.deck(user.getId());
            ru.mvp.rpgsite.cards.PlayerHero hero = game.ensureHero(user.getId());
            model.addAttribute("heroCard", deck.isEmpty() ? null : deck.get(0));
            model.addAttribute("hero", hero);
            model.addAttribute("branches", heroBranches(hero));
            return "cards-hero";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/hero/upgrade")
    public String upgradeHero(Principal principal, @RequestParam String branch, RedirectAttributes redirect) {
        try {
            game.upgradeHero(requireAccess(principal), branch);
            redirect.addFlashAttribute("message", "Ветка героя прокачана.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/hero";
    }

    @PostMapping("/cards/start")
    public String start(Principal principal, @RequestParam String raceCode, RedirectAttributes redirect) {
        try {
            game.grantStarter(game.requireUser(principal.getName()), raceCode);
            redirect.addFlashAttribute("message", "Стартовая колода выдана. Первая карта — главный герой.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards";
    }

    @GetMapping("/cards/{id}")
    public String card(Principal principal, @PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            model.addAttribute("card", game.requireOwnCard(user.getId(), id));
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

    @GetMapping("/cards/deck")
    public String deck(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (!game.hasCollection(user.getId())) {
                return "redirect:/cards";
            }
            List<CardGameService.CardView> deck = game.deck(user.getId());
            model.addAttribute("collection", game.collection(user.getId()));
            model.addAttribute("deck", deck);
            model.addAttribute("comboLines", comboLines(deck));
            return "cards-deck";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/deck")
    public String saveDeck(Principal principal, @RequestParam List<Long> cardIds, RedirectAttributes redirect) {
        try {
            game.saveDeck(requireAccess(principal), cardIds);
            redirect.addFlashAttribute("message", "Колода из 5 карт сохранена. Первая карта стала главным героем.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/cards/deck";
    }

    @GetMapping("/cards/battle")
    public String battleDeck(Principal principal, Model model, RedirectAttributes redirect) {
        try {
            UserAccount user = requireAccess(principal);
            if (!game.hasCollection(user.getId())) {
                return "redirect:/cards";
            }
            CardBattle active = battleRepo.findActiveForUser(user.getId()).orElse(null);
            model.addAttribute("activeBattleId", active == null ? null : active.getPublicId());
            List<CardGameService.CardView> deck = game.deck(user.getId());
            model.addAttribute("collection", game.collection(user.getId()));
            model.addAttribute("deck", deck);
            model.addAttribute("deckReady", game.hasSavedDeck(user.getId()));
            model.addAttribute("comboLines", comboLines(deck));
            return "cards-battle";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @PostMapping("/cards/battle/deck")
    public String saveBattleDeck(Principal principal, @RequestParam List<Long> cardIds, RedirectAttributes redirect) {
        try {
            game.saveDeck(requireAccess(principal), cardIds);
            redirect.addFlashAttribute("message", "Колода из 5 карт собрана. Можно искать соперника.");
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
            if (!game.hasSavedDeck(user.getId())) {
                redirect.addFlashAttribute("error", "Сначала соберите колоду из 5 карт.");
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
            model.addAttribute("enemy", enemy);
            model.addAttribute("myHero", me.hero());
            model.addAttribute("enemyHero", enemy.hero());
            model.addAttribute("myTurn", "ACTIVE".equals(battle.getStatus()) && battle.getTurnUserId().equals(user.getId()));
            model.addAttribute("remainingMs", battles.remainingMs(battle));
            model.addAttribute("turnSeconds", ru.mvp.rpgsite.cards.CardRules.TURN_SECONDS);
            model.addAttribute("chat", battles.chatOf(battle.getId()));
            CardReward reward = battles.rewardOf(battle.getId());
            boolean showReward = reward != null && reward.getUserId().equals(user.getId());
            model.addAttribute("reward", showReward ? reward : null);
            ru.mvp.rpgsite.cards.CardCatalog rewardCard = showReward ? game.requireCatalog(reward.getCatalogId()) : null;
            model.addAttribute("rewardCard", rewardCard);
            model.addAttribute("rewardRaceName", rewardCard == null ? null : ru.mvp.rpgsite.cards.CardRules.raceName(rewardCard.getRaceCode()));
            model.addAttribute("rewardRarityLabel", rewardCard == null ? null : ru.mvp.rpgsite.cards.CardRules.rarityLabel(rewardCard.getRarity()));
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
                players.add(new RatingRow(game.username(rating.getUserId()), rating.getRating(), rating.getWins(), rating.getLosses()));
            }
            model.addAttribute("players", players);
            List<CardRatingRow> cards = new ArrayList<>();
            game.topCards().forEach(card -> cards.add(new CardRatingRow(
                    game.username(card.getUserId()),
                    game.view(card).name(),
                    game.view(card).raceName(),
                    card.getStars(),
                    card.getRating()
            )));
            model.addAttribute("cards", cards);
            return "cards-rating";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards";
        }
    }

    @GetMapping("/cards/images/{filename}")
    public ResponseEntity<Resource> image(@PathVariable String filename) {
        if (!images.exists(filename)) {
            return ResponseEntity.notFound().build();
        }
        String lower = filename.toLowerCase();
        MediaType type = lower.endsWith(".png") ? MediaType.IMAGE_PNG
                : lower.endsWith(".webp") ? MediaType.parseMediaType("image/webp")
                : MediaType.IMAGE_JPEG;
        return ResponseEntity.ok().contentType(type).body(new FileSystemResource(images.file(filename)));
    }

    private UserAccount requireAccess(Principal principal) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        game.ensureRating(user.getId());
        return user;
    }

    private List<HeroBranchView> heroBranches(ru.mvp.rpgsite.cards.PlayerHero hero) {
        List<HeroBranchView> branches = new ArrayList<>();
        for (String code : List.of("BLADE", "WARD", "WILL")) {
            int rank = ru.mvp.rpgsite.cards.HeroTree.rankOf(hero, code);
            int nextCost = rank >= ru.mvp.rpgsite.cards.HeroTree.MAX_RANK
                    ? 0
                    : ru.mvp.rpgsite.cards.HeroTree.upgradeCost(rank);
            branches.add(new HeroBranchView(
                    code,
                    ru.mvp.rpgsite.cards.HeroTree.branchName(code),
                    rank,
                    nextCost,
                    ru.mvp.rpgsite.cards.HeroTree.nodeText(code, 1),
                    ru.mvp.rpgsite.cards.HeroTree.nodeText(code, 2),
                    ru.mvp.rpgsite.cards.HeroTree.nodeText(code, 3)
            ));
        }
        return branches;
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

    public record HeroBranchView(
            String code,
            String name,
            int rank,
            int nextCost,
            String rank1,
            String rank2,
            String rank3
    ) {
    }

    public record RatingRow(String username, int rating, int wins, int losses) {
    }

    public record CardRatingRow(String username, String name, String raceName, int stars, int rating) {
    }
}
