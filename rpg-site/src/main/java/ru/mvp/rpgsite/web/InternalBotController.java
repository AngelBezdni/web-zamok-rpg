package ru.mvp.rpgsite.web;

import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestHeader;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.payment.Subscription;
import ru.mvp.rpgsite.payment.SubscriptionService;
import ru.mvp.rpgsite.payment.TurnService;
import ru.mvp.rpgsite.user.AccountService;
import ru.mvp.rpgsite.user.TelegramUsername;
import ru.mvp.rpgsite.user.UserAccount;

@RestController
@RequestMapping("/api/internal")
public class InternalBotController {

    private final AppProperties properties;
    private final AccountService accounts;
    private final SubscriptionService subscriptions;
    private final TurnService turns;

    public InternalBotController(
            AppProperties properties,
            AccountService accounts,
            SubscriptionService subscriptions,
            TurnService turns
    ) {
        this.properties = properties;
        this.accounts = accounts;
        this.subscriptions = subscriptions;
        this.turns = turns;
    }

    @GetMapping("/users/by-telegram")
    public ResponseEntity<?> findByTelegram(
            @RequestHeader(value = "X-Bot-Secret", required = false) String secret,
            @RequestParam String telegramUsername
    ) {
        if (!authorized(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }
        try {
            return ResponseEntity.ok(userPayload(accounts.requireByTelegramUsername(telegramUsername)));
        } catch (BusinessException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @GetMapping("/subscription")
    public ResponseEntity<?> subscription(
            @RequestHeader(value = "X-Bot-Secret", required = false) String secret,
            @RequestParam(required = false) String telegramUsername,
            @RequestParam(required = false) Long telegramId
    ) {
        if (!authorized(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }
        try {
            UserAccount account;
            if (telegramUsername != null && !telegramUsername.isBlank()) {
                account = accounts.requireByTelegramUsername(telegramUsername);
            } else if (telegramId != null) {
                account = accounts.requireByTelegramId(telegramId);
            } else {
                throw new BusinessException("Укажите telegramUsername или telegramId.");
            }
            return ResponseEntity.ok(userPayload(account));
        } catch (BusinessException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/turns/consume")
    public ResponseEntity<?> consumeTurns(
            @RequestHeader(value = "X-Bot-Secret", required = false) String secret,
            @RequestBody ConsumeTurnsRequest request
    ) {
        if (!authorized(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }
        try {
            UserAccount account;
            if (request.telegramUsername() != null && !request.telegramUsername().isBlank()) {
                account = accounts.requireByTelegramUsername(request.telegramUsername());
            } else if (request.telegramId() != null) {
                account = accounts.requireByTelegramId(request.telegramId());
            } else {
                throw new BusinessException("Укажите telegramUsername или telegramId.");
            }
            int remaining = turns.consume(account, request.turns() == null ? 1 : request.turns());
            Map<String, Object> payload = userPayload(account);
            payload.put("turnsBalance", remaining);
            return ResponseEntity.ok(payload);
        } catch (BusinessException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    @PostMapping("/telegram/bind")
    public ResponseEntity<Map<String, String>> bind(
            @RequestHeader(value = "X-Bot-Secret", required = false) String secret,
            @RequestBody BindRequest request
    ) {
        if (!authorized(secret)) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "unauthorized"));
        }
        try {
            accounts.bindTelegram(request.code(), request.telegramId(), request.telegramUsername());
            return ResponseEntity.ok(Map.of("status", "bound"));
        } catch (BusinessException ex) {
            return ResponseEntity.badRequest().body(Map.of("error", ex.getMessage()));
        }
    }

    private Map<String, Object> userPayload(UserAccount account) {
        Subscription subscription = subscriptions.findByUser(account.getId()).orElse(null);
        boolean active = subscription != null && subscription.isActive();
        int turnsBalance = turns.balance(account.getId());
        String telegram = TelegramUsername.display(account.getTelegramUsername());
        Map<String, Object> payload = new LinkedHashMap<>();
        payload.put("id", account.getId());
        payload.put("username", account.getUsername());
        payload.put("email", account.getEmail() == null ? "" : account.getEmail());
        payload.put("telegramUsername", telegram == null ? "" : telegram);
        payload.put("telegramId", account.getTelegramId() == null ? "" : account.getTelegramId().toString());
        payload.put("subscriptionActive", active);
        payload.put("unlimitedTurns", active);
        payload.put("turnsBalance", turnsBalance);
        payload.put("accessGranted", active || turnsBalance > 0);
        payload.put("startsAt", subscription == null || subscription.getStartsAt() == null
                ? ""
                : subscription.getStartsAt().toString());
        payload.put("purchasedAt", subscription == null || subscription.getPurchasedAt() == null
                ? ""
                : subscription.getPurchasedAt().toString());
        payload.put("expiresAt", subscription == null || subscription.getExpiresAt() == null
                ? ""
                : subscription.getExpiresAt().toString());
        payload.put("payUrl", properties.getPublicUrl() + "/pay?telegram=" + (telegram == null ? "" : telegram));
        return payload;
    }

    private boolean authorized(String secret) {
        return secret != null && secret.equals(properties.getTelegram().getBindSecret());
    }

    public record BindRequest(String code, long telegramId, String telegramUsername) {
    }

    public record ConsumeTurnsRequest(String telegramUsername, Long telegramId, Integer turns) {
    }
}
