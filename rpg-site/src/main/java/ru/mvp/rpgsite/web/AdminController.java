package ru.mvp.rpgsite.web;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.admin.AdminService;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class AdminController {

    private final AdminService adminService;

    public AdminController(AdminService adminService) {
        this.adminService = adminService;
    }

    @GetMapping("/admin")
    public String admin(Principal principal, Model model) {
        UserAccount actor = adminService.requireActor(principal.getName());
        model.addAttribute("actor", actor);
        model.addAttribute("dashboard", adminService.dashboard());
        return "admin";
    }

    @PostMapping("/admin/admins")
    public String grantAdmin(
            Principal principal,
            @RequestParam String username,
            RedirectAttributes redirect
    ) {
        try {
            adminService.grantAdmin(principal.getName(), username);
            redirect.addFlashAttribute("message", "Пользователь назначен администратором.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/admins/{id}/revoke")
    public String revokeAdmin(
            Principal principal,
            @PathVariable Long id,
            RedirectAttributes redirect
    ) {
        try {
            adminService.revokeAdmin(principal.getName(), id);
            redirect.addFlashAttribute("message", "Права администратора сняты.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }

    @PostMapping("/admin/products/price")
    public String updatePrice(
            Principal principal,
            @RequestParam String productCode,
            @RequestParam int priceRub,
            RedirectAttributes redirect
    ) {
        try {
            adminService.updatePrice(principal.getName(), productCode, priceRub);
            redirect.addFlashAttribute("message", "Цена тарифа обновлена.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/admin";
    }
}
