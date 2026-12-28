package ru.mvp.rpgsite.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.cards.PlayerCardAdminService;
import ru.mvp.rpgsite.common.BusinessException;

@Controller
public class AdminPlayerCardController {

    private final PlayerCardAdminService cards;

    public AdminPlayerCardController(PlayerCardAdminService cards) {
        this.cards = cards;
    }

    @GetMapping("/admin/player-cards")
    public String list(Model model) {
        model.addAttribute("players", cards.players());
        return "admin-player-cards";
    }

    @GetMapping("/admin/player-cards/{userId}")
    public String player(@PathVariable Long userId, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("player", cards.player(userId));
            return "admin-player-card-user";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/player-cards";
        }
    }

    @PostMapping("/admin/player-cards/{userId}/cards/{cardId}/delete")
    public String deleteCard(
            @PathVariable Long userId,
            @PathVariable Long cardId,
            RedirectAttributes redirect
    ) {
        try {
            cards.deleteCard(userId, cardId);
            redirect.addFlashAttribute("message", "Карта удалена у пользователя.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/player-cards/" + userId;
    }

    @PostMapping("/admin/player-cards/{userId}/spells/{spellId}/delete")
    public String deleteSpell(
            @PathVariable Long userId,
            @PathVariable Long spellId,
            RedirectAttributes redirect
    ) {
        try {
            cards.deleteSpell(userId, spellId);
            redirect.addFlashAttribute("message", "Заклинание удалено у пользователя.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/player-cards/" + userId;
    }

    @PostMapping("/admin/player-cards/{userId}/clear")
    public String clearUser(@PathVariable Long userId, RedirectAttributes redirect) {
        try {
            cards.clearUser(userId);
            redirect.addFlashAttribute("message", "Карты пользователя удалены.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/player-cards/" + userId;
    }

    @PostMapping("/admin/player-cards/clear-all")
    public String clearAll(RedirectAttributes redirect) {
        int cleared = cards.clearAll();
        redirect.addFlashAttribute("message", "Карты удалены у пользователей: " + cleared + ".");
        return "redirect:/admin/player-cards";
    }
}
