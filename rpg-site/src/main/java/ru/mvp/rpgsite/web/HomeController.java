package ru.mvp.rpgsite.web;

import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.payment.PaymentService;

@Controller
public class HomeController {

    private final PaymentService payments;
    private final AppProperties properties;

    public HomeController(PaymentService payments, AppProperties properties) {
        this.payments = payments;
        this.properties = properties;
    }

    @GetMapping("/")
    public String home(Model model) {
        model.addAttribute("products", payments.subscriptionCatalog());
        model.addAttribute("turnPacks", payments.turnPackCatalog());
        model.addAttribute("cardGames", payments.cardGameCatalog());
        model.addAttribute("botUrl", properties.getTelegram().botUrl());
        return "index";
    }
}
