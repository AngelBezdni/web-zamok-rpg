package ru.mvp.rpgsite.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.cards.CardOrderService;
import ru.mvp.rpgsite.common.BusinessException;

@Controller
public class AdminCardOrderController {

    private final CardOrderService orders;

    public AdminCardOrderController(CardOrderService orders) {
        this.orders = orders;
    }

    @GetMapping("/admin/card-orders")
    public String list(Model model) {
        model.addAttribute("orders", orders.all());
        return "admin-card-orders";
    }

    @GetMapping("/admin/card-orders/{id}")
    public String detail(@PathVariable Long id, Model model, RedirectAttributes redirect) {
        try {
            model.addAttribute("detail", orders.detail(id));
            return "admin-card-order";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/card-orders";
        }
    }

    @PostMapping("/admin/card-orders/{id}/status")
    public String status(
            @PathVariable Long id,
            @RequestParam String status,
            @RequestParam(required = false) String adminNote,
            RedirectAttributes redirect
    ) {
        try {
            orders.updateStatus(id, status, adminNote);
            redirect.addFlashAttribute("message", "Статус заявки обновлён.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin/card-orders/" + id;
    }

    @PostMapping("/admin/card-orders/{id}/implement")
    public String implement(
            @PathVariable Long id,
            CardOrderService.ImplementForm form,
            RedirectAttributes redirect
    ) {
        try {
            String target = orders.implement(id, form);
            redirect.addFlashAttribute("message", "Карта внедрена в каталог. Можно загрузить изображение и включить выпадение.");
            return "redirect:" + target;
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/admin/card-orders/" + id;
        }
    }
}
