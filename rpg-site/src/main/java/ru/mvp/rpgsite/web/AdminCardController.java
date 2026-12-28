package ru.mvp.rpgsite.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.multipart.MultipartFile;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.cards.CardAdminService;
import ru.mvp.rpgsite.cards.CardCatalog;
import ru.mvp.rpgsite.cards.CardRules;
import ru.mvp.rpgsite.common.BusinessException;

@Controller
public class AdminCardController {

    private final CardAdminService cards;

    public AdminCardController(CardAdminService cards) {
        this.cards = cards;
    }

    @GetMapping("/admin/cards")
    public String list(Model model) {
        model.addAttribute("cards", cards.table());
        model.addAttribute("spells", cards.spellTable());
        model.addAttribute("races", cards.races());
        model.addAttribute("classes", CardRules.classes());
        model.addAttribute("rarities", CardRules.rarities());
        return "admin-cards";
    }

    @GetMapping("/admin/cards/new")
    public String create(Model model) {
        fill(model, cards.form(null));
        return "admin-card-form";
    }

    @GetMapping("/admin/cards/{id}")
    public String edit(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            fill(model, cards.form(id));
            return "admin-card-form";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/cards";
        }
    }

    @PostMapping("/admin/cards")
    public String save(
            CardAdminService.CardForm form,
            @RequestParam(required = false) MultipartFile image,
            RedirectAttributes redirect
    ) {
        try {
            CardCatalog saved = cards.save(form, image);
            redirect.addFlashAttribute("message", "Карта сохранена. Выпадение зависит от галочки пула.");
            return "redirect:/admin/cards/" + saved.getId();
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return form.id == null ? "redirect:/admin/cards/new" : "redirect:/admin/cards/" + form.id;
        }
    }

    @PostMapping("/admin/cards/{id}/row")
    public String saveRow(
            @PathVariable Long id,
            CardAdminService.CardRowForm form,
            @RequestParam(required = false) MultipartFile image,
            RedirectAttributes redirect
    ) {
        form.id = id;
        try {
            cards.saveRow(form, image);
            redirect.addFlashAttribute("message", "Карта сохранена.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/cards#card-" + id;
    }

    @PostMapping("/admin/spells/{id}")
    public String saveSpell(
            @PathVariable Long id,
            CardAdminService.SpellRowForm form,
            @RequestParam(required = false) MultipartFile image,
            RedirectAttributes redirect
    ) {
        form.id = id;
        try {
            cards.saveSpell(form, image);
            redirect.addFlashAttribute("message", "Заклинание сохранено.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/cards#spell-" + id;
    }

    @PostMapping("/admin/cards/sync-images")
    public String sync(RedirectAttributes redirect) {
        int attached = cards.syncImages();
        redirect.addFlashAttribute("message", "Подхвачено изображений: " + attached + ".");
        return "redirect:/admin/cards";
    }

    private void fill(Model model, CardAdminService.CardForm form) {
        model.addAttribute("form", form);
        model.addAttribute("races", cards.races());
        model.addAttribute("classes", CardRules.classes());
        model.addAttribute("rarities", CardRules.rarities());
    }
}
