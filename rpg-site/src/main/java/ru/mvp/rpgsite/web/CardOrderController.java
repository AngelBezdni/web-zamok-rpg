package ru.mvp.rpgsite.web;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.cards.CardGameService;
import ru.mvp.rpgsite.cards.CardOrderService;
import ru.mvp.rpgsite.cards.CardRaceRepository;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.payment.PaymentService;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class CardOrderController {

    private final CardGameService game;
    private final CardOrderService orders;
    private final CardRaceRepository races;
    private final PaymentService payments;

    public CardOrderController(
            CardGameService game,
            CardOrderService orders,
            CardRaceRepository races,
            PaymentService payments
    ) {
        this.game = game;
        this.orders = orders;
        this.races = races;
        this.payments = payments;
    }

    @GetMapping("/cards/order")
    public String hub(Principal principal, Model model) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            model.addAttribute("products", payments.cardGameCatalog());
            return "cards-buy";
        }
        fillCommon(model, user);
        return "cards-order";
    }

    @GetMapping("/cards/order/character")
    public String character(Principal principal, Model model) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            model.addAttribute("products", payments.cardGameCatalog());
            return "cards-buy";
        }
        fillCommon(model, user);
        model.addAttribute("form", orders.emptyCharacter());
        return "cards-order-character";
    }

    @PostMapping("/cards/order/character")
    public String submitCharacter(
            Principal principal,
            CardOrderService.CharacterForm form,
            RedirectAttributes redirect
    ) {
        try {
            orders.submitCharacter(requireAccess(principal), form);
            redirect.addFlashAttribute("message", "Заявка на карту персонажа отправлена.");
            return "redirect:/cards/order";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/order/character";
        }
    }

    @GetMapping("/cards/order/spell")
    public String spell(Principal principal, Model model) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            model.addAttribute("products", payments.cardGameCatalog());
            return "cards-buy";
        }
        fillCommon(model, user);
        model.addAttribute("form", orders.emptySpell());
        return "cards-order-spell";
    }

    @PostMapping("/cards/order/spell")
    public String submitSpell(
            Principal principal,
            CardOrderService.SpellForm form,
            RedirectAttributes redirect
    ) {
        try {
            orders.submitSpell(requireAccess(principal), form);
            redirect.addFlashAttribute("message", "Заявка на карту заклинания отправлена.");
            return "redirect:/cards/order";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/cards/order/spell";
        }
    }

    private void fillCommon(Model model, UserAccount user) {
        model.addAttribute("orders", orders.mine(user.getId()));
        model.addAttribute("races", races.findAllByOrderByNameAsc());
        model.addAttribute("classes", CardRules.classes());
        model.addAttribute("rarities", CardRules.rarities());
    }

    private UserAccount requireAccess(Principal principal) {
        UserAccount user = game.requireUser(principal.getName());
        if (!game.hasAccess(user)) {
            throw new BusinessException("Сначала купите доступ к «Этому жестокому миру».");
        }
        return user;
    }
}
