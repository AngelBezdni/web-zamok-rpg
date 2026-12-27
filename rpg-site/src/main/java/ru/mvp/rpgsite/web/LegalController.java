package ru.mvp.rpgsite.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class LegalController {

    @GetMapping("/company")
    public String company(Model model) {
        model.addAttribute("title", "Данные о компании");
        model.addAttribute("page", "company");
        return "legal";
    }

    @GetMapping("/requisites")
    public String requisites(Model model) {
        model.addAttribute("title", "Реквизиты");
        model.addAttribute("page", "requisites");
        return "legal";
    }

    @GetMapping("/contacts")
    public String contacts(Model model) {
        model.addAttribute("title", "Контакты");
        model.addAttribute("page", "contacts");
        return "legal";
    }

    @GetMapping("/complaints")
    public String complaints(Model model) {
        model.addAttribute("title", "Жалобы");
        model.addAttribute("page", "complaints");
        return "legal";
    }

    @GetMapping("/privacy")
    public String privacy(Model model) {
        model.addAttribute("title", "Политика конфиденциальности");
        model.addAttribute("page", "privacy");
        return "legal";
    }

    @GetMapping("/terms")
    public String terms(Model model) {
        model.addAttribute("title", "Пользовательское соглашение");
        model.addAttribute("page", "terms");
        return "legal";
    }

    @GetMapping("/offer")
    public String offer(Model model) {
        model.addAttribute("title", "Публичная оферта");
        model.addAttribute("page", "offer");
        return "legal";
    }

    @GetMapping("/refund")
    public String refund(Model model) {
        model.addAttribute("title", "Возврат и отмена");
        model.addAttribute("page", "refund");
        return "legal";
    }
}
