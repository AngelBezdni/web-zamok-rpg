package ru.mvp.rpgsite.world;

import java.util.Map;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.user.AccountService;

@RestController
@RequestMapping("/api/v1/world/auth")
public class WorldAuthController {

    private final AppAuthService auth;
    private final AccountService accounts;

    public WorldAuthController(AppAuthService auth, AccountService accounts) {
        this.auth = auth;
        this.accounts = accounts;
    }

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest body) {
        return ResponseEntity.ok(auth.login(body.username(), body.password()));
    }

    @PostMapping("/refresh")
    public ResponseEntity<Map<String, Object>> refresh(@RequestBody RefreshRequest body) {
        return ResponseEntity.ok(auth.refresh(body.refreshToken()));
    }

    @PostMapping("/logout")
    public ResponseEntity<Map<String, Object>> logout(
            @RequestBody(required = false) RefreshRequest body,
            @RequestHeader(value = "Authorization", required = false) String authorization
    ) {
        String access = bearer(authorization);
        String refresh = body == null ? null : body.refreshToken();
        auth.logout(refresh, access);
        return ResponseEntity.ok(Map.of("ok", true));
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest body) {
        return ResponseEntity.ok(auth.startRegistration(
                body.username(),
                body.telegramUsername(),
                body.email(),
                body.password(),
                body.passwordRepeat()
        ));
    }

    @PostMapping("/confirm")
    public ResponseEntity<Map<String, Object>> confirm(@RequestBody ConfirmRequest body) {
        return ResponseEntity.ok(auth.confirmRegistration(body.ticket(), body.code()));
    }

    @PostMapping("/resend")
    public ResponseEntity<Map<String, Object>> resend(@RequestBody TicketRequest body) {
        return ResponseEntity.ok(auth.resendRegistration(body.ticket()));
    }

    @PostMapping("/forgot")
    public ResponseEntity<Map<String, Object>> forgot(@RequestBody ForgotRequest body) {
        accounts.requestPasswordReset(body.login());
        return ResponseEntity.ok(Map.of(
                "message",
                "Если у аккаунта есть подтверждённая почта, письмо для сброса уже отправлено."
        ));
    }

    @PostMapping("/reset")
    public ResponseEntity<Map<String, Object>> reset(@RequestBody ResetRequest body) {
        accounts.resetPassword(body.token(), body.password(), body.passwordRepeat());
        return ResponseEntity.ok(Map.of("message", "Пароль обновлён. Войдите с новым паролем."));
    }

    private static String bearer(String authorization) {
        if (authorization != null && authorization.regionMatches(true, 0, "Bearer ", 0, 7)) {
            return authorization.substring(7).trim();
        }
        return null;
    }

    public record LoginRequest(String username, String password) {
    }

    public record RefreshRequest(String refreshToken) {
    }

    public record RegisterRequest(
            String username,
            String telegramUsername,
            String email,
            String password,
            String passwordRepeat
    ) {
    }

    public record ConfirmRequest(String ticket, String code) {
    }

    public record TicketRequest(String ticket) {
    }

    public record ForgotRequest(String login) {
    }

    public record ResetRequest(String token, String password, String passwordRepeat) {
    }
}
