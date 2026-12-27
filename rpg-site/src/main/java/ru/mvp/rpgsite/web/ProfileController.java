package ru.mvp.rpgsite.web;

import java.security.Principal;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.payment.SubscriptionService;
import ru.mvp.rpgsite.payment.TurnService;
import ru.mvp.rpgsite.user.AccountService;
import ru.mvp.rpgsite.user.TelegramUsername;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class ProfileController {

    private final AccountService accounts;
    private final AppProperties properties;
    private final SubscriptionService subscriptions;
    private final TurnService turns;

    public ProfileController(
            AccountService accounts,
            AppProperties properties,
            SubscriptionService subscriptions,
            TurnService turns
    ) {
        this.accounts = accounts;
        this.properties = properties;
        this.subscriptions = subscriptions;
        this.turns = turns;
    }

    @GetMapping("/profile")
    public String profile(Principal principal, Model model) {
        fillProfile(principal.getName(), model);
        return "profile";
    }

    @PostMapping("/profile/email")
    public String bindEmail(Principal principal, @RequestParam String email, RedirectAttributes redirect) {
        try {
            accounts.requestEmailBind(principal.getName(), email);
            redirect.addFlashAttribute("message", "Код подтверждения отправлен на почту. Введите его ниже.");
            redirect.addFlashAttribute("awaitingEmailCode", true);
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/email/confirm")
    public String confirmEmail(Principal principal, @RequestParam String code, RedirectAttributes redirect) {
        try {
            accounts.confirmEmail(principal.getName(), code);
            redirect.addFlashAttribute("message", "Почта подтверждена и привязана к аккаунту.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            redirect.addFlashAttribute("awaitingEmailCode", true);
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/telegram-username")
    public String telegramUsername(
            Principal principal,
            @RequestParam String telegramUsername,
            RedirectAttributes redirect
    ) {
        try {
            accounts.setTelegramUsername(principal.getName(), telegramUsername);
            redirect.addFlashAttribute("message", "Логин Telegram сохранён.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/password")
    public String changePassword(
            Principal principal,
            @RequestParam String currentPassword,
            @RequestParam String newPassword,
            @RequestParam String newPasswordRepeat,
            RedirectAttributes redirect
    ) {
        try {
            accounts.changePassword(principal.getName(), currentPassword, newPassword, newPasswordRepeat);
            redirect.addFlashAttribute("message", "Пароль изменён.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/telegram/code")
    public String telegramCode(Principal principal, RedirectAttributes redirect) {
        try {
            String code = accounts.createTelegramBindCode(principal.getName());
            redirect.addFlashAttribute("bindCode", code);
            redirect.addFlashAttribute("message", "Код привязки создан. Отправьте его боту или подтвердите в песочнице.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/telegram/sandbox")
    public String telegramSandbox(
            Principal principal,
            @RequestParam String code,
            @RequestParam long telegramId,
            @RequestParam(required = false) String telegramUsername,
            RedirectAttributes redirect
    ) {
        if (!properties.getPayments().isSandbox()) {
            redirect.addFlashAttribute("error", "Песочница выключена. Привязку подтверждает бот.");
            return "redirect:/profile";
        }
        try {
            UserAccount account = accounts.requireByUsername(principal.getName());
            String username = telegramUsername == null || telegramUsername.isBlank()
                    ? account.getTelegramUsername()
                    : telegramUsername;
            accounts.bindTelegram(code, telegramId, username);
            redirect.addFlashAttribute("message",
                    "Telegram привязан к логину " + account.getUsername() + ". Второй аккаунт с этим Telegram создать нельзя.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/profile";
    }

    @PostMapping("/profile/telegram/unbind")
    public String unbind(Principal principal, RedirectAttributes redirect) {
        accounts.unbindTelegram(principal.getName());
        redirect.addFlashAttribute("message", "Числовой Telegram ID отвязан. Логин Telegram в аккаунте сохранён.");
        return "redirect:/profile";
    }

    private void fillProfile(String username, Model model) {
        UserAccount account = accounts.requireByUsername(username);
        model.addAttribute("account", account);
        model.addAttribute("telegramDisplay", TelegramUsername.display(account.getTelegramUsername()));
        model.addAttribute("botUsername", properties.getTelegram().getBotUsername());
        model.addAttribute("sandbox", properties.getPayments().isSandbox());
        model.addAttribute("subscriptionActive", subscriptions.isActive(account.getId()));
        model.addAttribute("subscription", subscriptions.findByUser(account.getId()).orElse(null));
        model.addAttribute("turnsBalance", turns.balance(account.getId()));
    }
}
