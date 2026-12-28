package ru.mvp.rpgsite.web;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.payment.PaymentOrder;
import ru.mvp.rpgsite.payment.PaymentService;
import ru.mvp.rpgsite.payment.SubscriptionService;
import ru.mvp.rpgsite.payment.TurnService;
import ru.mvp.rpgsite.payment.alfa.AlfaBankClient;
import ru.mvp.rpgsite.user.AccountService;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class PaymentController {

    private final AccountService accounts;
    private final PaymentService payments;
    private final SubscriptionService subscriptions;
    private final TurnService turns;
    private final AppProperties properties;
    private final AlfaBankClient alfa;

    public PaymentController(
            AccountService accounts,
            PaymentService payments,
            SubscriptionService subscriptions,
            TurnService turns,
            AppProperties properties,
            AlfaBankClient alfa
    ) {
        this.accounts = accounts;
        this.payments = payments;
        this.subscriptions = subscriptions;
        this.turns = turns;
        this.properties = properties;
        this.alfa = alfa;
    }

    @GetMapping("/profile/payments")
    public String payments(Principal principal, Model model) {
        UserAccount account = accounts.requireByUsername(principal.getName());
        model.addAttribute("account", account);
        model.addAttribute("products", payments.subscriptionCatalog());
        model.addAttribute("turnPacks", payments.turnPackCatalog());
        model.addAttribute("cardGames", payments.cardGameCatalog());
        model.addAttribute("cardGameAccess", account.isCardGameAccess() || account.isAdmin());
        model.addAttribute("orders", payments.history(account.getId()));
        model.addAttribute("subscription", subscriptions.findByUser(account.getId()).orElse(null));
        model.addAttribute("subscriptionActive", subscriptions.isActive(account.getId()));
        model.addAttribute("turnsBalance", turns.balance(account.getId()));
        return "payments";
    }

    @PostMapping("/profile/payments")
    public String create(Principal principal, @RequestParam String productCode, RedirectAttributes redirect) {
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            PaymentOrder order = payments.createOrder(account, productCode);
            return "redirect:/profile/payments/" + order.getPublicId();
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/profile/payments";
        }
    }

    @GetMapping("/profile/payments/{publicId}")
    public String order(Principal principal, @PathVariable String publicId, Model model, RedirectAttributes redirect) {
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            payments.refreshFromBank(publicId);
            PaymentOrder order = payments.requireOwnOrder(account, publicId);
            model.addAttribute("order", order);
            model.addAttribute("acquiringReady", alfa.isConfigured());
            model.addAttribute("sandbox", properties.getPayments().isSandbox() && !alfa.isConfigured());
            return "payment-order";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/profile/payments";
        }
    }

    @PostMapping("/profile/payments/{publicId}/card")
    public String payByCard(Principal principal, @PathVariable String publicId, RedirectAttributes redirect) {
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            String paymentUrl = payments.startCardPayment(account, publicId);
            if (paymentUrl == null) {
                return "redirect:/profile/payments/" + publicId;
            }
            return "redirect:" + paymentUrl;
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/profile/payments/" + publicId;
        }
    }

    @PostMapping("/profile/payments/{publicId}/sandbox")
    public String sandboxPay(Principal principal, @PathVariable String publicId, RedirectAttributes redirect) {
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            payments.sandboxPay(account, publicId);
            PaymentOrder order = payments.requireOwnOrder(account, publicId);
            if (order.getProduct().isSubscription()) {
                redirect.addFlashAttribute("message", "Тестовая оплата картой записана. Подписка активирована, срок действия сохранён.");
            } else if (order.getProduct().isGrantsCardAccess()) {
                redirect.addFlashAttribute("message", "Тестовая оплата картой записана. Доступ к «Этому жестокому миру» открыт навсегда.");
            } else {
                redirect.addFlashAttribute("message", "Тестовая оплата картой записана. Ходы пакета прибавлены к текущему балансу.");
            }
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile/payments/" + publicId;
    }

    @GetMapping("/pay")
    public String payFromTelegram(
            Principal principal,
            @RequestParam(required = false) String telegram,
            RedirectAttributes redirect
    ) {
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            if (telegram != null && !telegram.isBlank() && account.getTelegramUsername() != null) {
                String expected = account.getTelegramUsername();
                String actual = telegram.startsWith("@") ? telegram.substring(1) : telegram;
                if (!expected.equalsIgnoreCase(actual)) {
                    throw new BusinessException("Эта ссылка оплаты выдана другому Telegram. Войдите в свой аккаунт.");
                }
            }
            return "redirect:/profile/payments";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return "redirect:/profile/payments";
        }
    }

    @GetMapping("/pay/success")
    public String paySuccess(
            @RequestParam(required = false) String order,
            @RequestParam(required = false) String orderId,
            RedirectAttributes redirect
    ) {
        String publicId = null;
        try {
            publicId = payments.resolvePublicId(order, orderId);
            PaymentOrder paid = payments.refreshFromBank(publicId);
            if (paid.getStatus().name().equals("PAID")) {
                if (paid.getProduct().isSubscription()) {
                    redirect.addFlashAttribute("message", "Оплата картой прошла. Подписка обновлена, ходы на этот срок не ограничены.");
                } else if (paid.getProduct().isGrantsCardAccess()) {
                    redirect.addFlashAttribute("message", "Оплата картой прошла. Доступ к «Этому жестокому миру» открыт навсегда.");
                } else {
                    redirect.addFlashAttribute("message", "Оплата картой прошла. Пакет ходов зачислен на баланс.");
                }
            } else {
                redirect.addFlashAttribute("message", "Банк ещё подтверждает оплату. Обновите страницу через минуту.");
            }
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return publicId == null ? "redirect:/profile/payments" : "redirect:/profile/payments/" + publicId;
    }

    @GetMapping("/pay/fail")
    public String payFail(
            @RequestParam(required = false) String order,
            @RequestParam(required = false) String orderId,
            RedirectAttributes redirect
    ) {
        String publicId = null;
        try {
            publicId = payments.resolvePublicId(order, orderId);
            payments.refreshFromBank(publicId);
            redirect.addFlashAttribute("error", "Оплата картой не завершена. Можно попробовать ещё раз.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return publicId == null ? "redirect:/profile/payments" : "redirect:/profile/payments/" + publicId;
    }
}
