package ru.mvp.rpgsite.web;

import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpSession;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.context.SecurityContext;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.web.context.HttpSessionSecurityContextRepository;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.AccountService;
import ru.mvp.rpgsite.user.PendingRegistration;
import ru.mvp.rpgsite.user.TelegramUsername;
import ru.mvp.rpgsite.user.UserAccount;

@Controller
public class AuthController {

    static final String PENDING_REGISTRATION = "pendingRegistration";

    private final AccountService accounts;
    private final UserDetailsService userDetailsService;

    public AuthController(AccountService accounts, UserDetailsService userDetailsService) {
        this.accounts = accounts;
        this.userDetailsService = userDetailsService;
    }

    @GetMapping("/register")
    public String registerForm() {
        return "register";
    }

    @PostMapping("/register")
    public String register(
            @RequestParam String username,
            @RequestParam String telegramUsername,
            @RequestParam String email,
            @RequestParam String password,
            @RequestParam String passwordRepeat,
            HttpSession session,
            Model model
    ) {
        try {
            PendingRegistration pending = accounts.startRegistration(
                    username, telegramUsername, email, password, passwordRepeat);
            session.setAttribute(PENDING_REGISTRATION, pending);
            return "redirect:/register/confirm";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("username", username);
            model.addAttribute("telegramUsername", telegramUsername);
            model.addAttribute("email", email);
            return "register";
        }
    }

    @GetMapping("/register/confirm")
    public String confirmForm(HttpSession session, Model model, RedirectAttributes redirect) {
        PendingRegistration pending = pending(session);
        if (pending == null) {
            redirect.addFlashAttribute("error", "Сначала заполните форму регистрации.");
            return "redirect:/register";
        }
        model.addAttribute("email", pending.getEmail());
        model.addAttribute("telegramUsername", TelegramUsername.display(pending.getTelegramUsername()));
        return "register-confirm";
    }

    @PostMapping("/register/confirm")
    public String confirm(
            @RequestParam String code,
            HttpServletRequest request,
            HttpSession session,
            Model model
    ) {
        PendingRegistration pending = pending(session);
        try {
            UserAccount account = accounts.completeRegistration(pending, code);
            session.removeAttribute(PENDING_REGISTRATION);
            authenticate(request, account.getUsername());
            return "redirect:/profile";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            if (pending != null) {
                model.addAttribute("email", pending.getEmail());
                model.addAttribute("telegramUsername", TelegramUsername.display(pending.getTelegramUsername()));
            }
            return pending == null ? "register" : "register-confirm";
        } catch (Exception ex) {
            model.addAttribute("error", "Аккаунт создан, но автоматический вход не выполнен. Войдите вручную.");
            return "login";
        }
    }

    @PostMapping("/register/resend")
    public String resend(HttpSession session, RedirectAttributes redirect) {
        PendingRegistration pending = pending(session);
        try {
            accounts.resendRegistrationCode(pending);
            session.setAttribute(PENDING_REGISTRATION, pending);
            redirect.addFlashAttribute("message", "Новый код отправлен на почту.");
            return "redirect:/register/confirm";
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
            return pending == null ? "redirect:/register" : "redirect:/register/confirm";
        }
    }

    @GetMapping("/login")
    public String login() {
        return "login";
    }

    @GetMapping("/forgot-password")
    public String forgotForm() {
        return "forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgot(@RequestParam String login, RedirectAttributes redirect) {
        try {
            accounts.requestPasswordReset(login);
            redirect.addFlashAttribute("message",
                    "Если у аккаунта есть подтверждённая почта, письмо для сброса уже отправлено. Новый аккаунт создавать не нужно.");
        } catch (BusinessException ex) {
            redirect.addFlashAttribute("error", ex.getMessage());
        }
        return "redirect:/forgot-password";
    }

    @GetMapping("/reset-password")
    public String resetForm(@RequestParam String token, Model model) {
        model.addAttribute("token", token);
        return "reset-password";
    }

    @PostMapping("/reset-password")
    public String reset(
            @RequestParam String token,
            @RequestParam String password,
            @RequestParam String passwordRepeat,
            Model model,
            RedirectAttributes redirect
    ) {
        try {
            accounts.resetPassword(token, password, passwordRepeat);
            redirect.addFlashAttribute("message", "Пароль обновлён. Войдите с новым паролем.");
            return "redirect:/login";
        } catch (BusinessException ex) {
            model.addAttribute("error", ex.getMessage());
            model.addAttribute("token", token);
            return "reset-password";
        }
    }

    private PendingRegistration pending(HttpSession session) {
        Object value = session.getAttribute(PENDING_REGISTRATION);
        return value instanceof PendingRegistration pending ? pending : null;
    }

    private void authenticate(HttpServletRequest request, String username) {
        UserDetails user = userDetailsService.loadUserByUsername(username);
        UsernamePasswordAuthenticationToken authentication =
                new UsernamePasswordAuthenticationToken(user, null, user.getAuthorities());
        SecurityContext context = SecurityContextHolder.createEmptyContext();
        context.setAuthentication(authentication);
        SecurityContextHolder.setContext(context);
        request.getSession(true).setAttribute(
                HttpSessionSecurityContextRepository.SPRING_SECURITY_CONTEXT_KEY, context);
    }
}
