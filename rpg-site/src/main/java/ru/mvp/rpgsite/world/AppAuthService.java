package ru.mvp.rpgsite.world;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.LinkedHashMap;
import java.util.Map;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.common.TokenHasher;
import ru.mvp.rpgsite.user.AccountService;
import ru.mvp.rpgsite.user.PendingRegistration;
import ru.mvp.rpgsite.user.UserAccount;
import ru.mvp.rpgsite.user.UserAccountRepository;

@Service
public class AppAuthService implements AppTokenRevoker {

    public static final int ACCESS_MINUTES = 30;
    public static final int REFRESH_DAYS = 30;

    private final UserDetailsService userDetailsService;
    private final PasswordEncoder passwordEncoder;
    private final UserAccountRepository users;
    private final AccountService accounts;
    private final AppAccessTokenRepository accessTokens;
    private final AppRefreshTokenRepository refreshTokens;
    private final AppPendingRegistrationRepository pendingRegistrations;

    public AppAuthService(
            UserDetailsService userDetailsService,
            PasswordEncoder passwordEncoder,
            UserAccountRepository users,
            AccountService accounts,
            AppAccessTokenRepository accessTokens,
            AppRefreshTokenRepository refreshTokens,
            AppPendingRegistrationRepository pendingRegistrations
    ) {
        this.userDetailsService = userDetailsService;
        this.passwordEncoder = passwordEncoder;
        this.users = users;
        this.accounts = accounts;
        this.accessTokens = accessTokens;
        this.refreshTokens = refreshTokens;
        this.pendingRegistrations = pendingRegistrations;
    }

    @Transactional
    public Map<String, Object> login(String username, String password) {
        UserDetails details;
        try {
            details = userDetailsService.loadUserByUsername(username);
        } catch (UsernameNotFoundException ex) {
            throw new BusinessException("Неверный логин или пароль.");
        }
        if (password == null || !passwordEncoder.matches(password, details.getPassword())) {
            throw new BusinessException("Неверный логин или пароль.");
        }
        UserAccount account = users.findByUsernameIgnoreCase(details.getUsername())
                .orElseThrow(() -> new BusinessException("Неверный логин или пароль."));
        return issue(account);
    }

    @Transactional
    public Map<String, Object> refresh(String refreshToken) {
        AppRefreshToken stored = refreshTokens.findByTokenHash(TokenHasher.sha256(refreshToken == null ? "" : refreshToken))
                .orElseThrow(() -> new BusinessException("Сессия приложения истекла. Войдите снова."));
        if (stored.getExpiresAt().isBefore(Instant.now())) {
            refreshTokens.delete(stored);
            throw new BusinessException("Сессия приложения истекла. Войдите снова.");
        }
        UserAccount account = users.findById(stored.getUserId())
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
        refreshTokens.delete(stored);
        accessTokens.deleteByUserId(account.getId());
        return issue(account);
    }

    @Transactional
    public void logout(String refreshToken, String accessToken) {
        if (refreshToken != null && !refreshToken.isBlank()) {
            refreshTokens.deleteByTokenHash(TokenHasher.sha256(refreshToken));
        }
        if (accessToken != null && !accessToken.isBlank()) {
            accessTokens.findByTokenHash(TokenHasher.sha256(accessToken)).ifPresent(accessTokens::delete);
        }
    }

    @Transactional
    public UserAccount requireAccessToken(String rawToken) {
        if (rawToken == null || rawToken.isBlank()) {
            return null;
        }
        AppAccessToken stored = accessTokens.findByTokenHash(TokenHasher.sha256(rawToken)).orElse(null);
        if (stored == null || stored.getExpiresAt().isBefore(Instant.now())) {
            if (stored != null) {
                accessTokens.delete(stored);
            }
            return null;
        }
        return users.findById(stored.getUserId()).orElse(null);
    }

    @Transactional
    public Map<String, Object> startRegistration(
            String username,
            String telegramUsername,
            String email,
            String password,
            String passwordRepeat
    ) {
        PendingRegistration pending = accounts.startRegistration(
                username, telegramUsername, email, password, passwordRepeat);
        String ticket = TokenHasher.randomToken();
        AppPendingRegistration row = new AppPendingRegistration();
        row.setTicket(ticket);
        row.setUsername(pending.getUsername());
        row.setPasswordHash(pending.getPasswordHash());
        row.setEmail(pending.getEmail());
        row.setTelegramUsername(pending.getTelegramUsername());
        row.setCodeHash(pending.getCodeHash());
        row.setExpiresAt(pending.getExpiresAt());
        pendingRegistrations.save(row);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ticket", ticket);
        body.put("email", pending.getEmail());
        return body;
    }

    @Transactional
    public Map<String, Object> confirmRegistration(String ticket, String code) {
        AppPendingRegistration row = pendingRegistrations.findById(ticket == null ? "" : ticket)
                .orElseThrow(() -> new BusinessException("Сначала заполните форму регистрации."));
        PendingRegistration pending = toPending(row);
        UserAccount account = accounts.completeRegistration(pending, code);
        pendingRegistrations.delete(row);
        return issue(account);
    }

    @Transactional
    public Map<String, Object> resendRegistration(String ticket) {
        AppPendingRegistration row = pendingRegistrations.findById(ticket == null ? "" : ticket)
                .orElseThrow(() -> new BusinessException("Сначала заполните форму регистрации."));
        PendingRegistration pending = toPending(row);
        accounts.resendRegistrationCode(pending);
        row.setCodeHash(pending.getCodeHash());
        row.setExpiresAt(pending.getExpiresAt());
        pendingRegistrations.save(row);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("ticket", ticket);
        body.put("email", pending.getEmail());
        return body;
    }

    @Override
    @Transactional
    public void revokeAll(Long userId) {
        if (userId == null) {
            return;
        }
        accessTokens.deleteByUserId(userId);
        refreshTokens.deleteByUserId(userId);
    }

    private Map<String, Object> issue(UserAccount account) {
        Instant now = Instant.now();
        String access = TokenHasher.randomToken();
        String refresh = TokenHasher.randomToken();
        AppAccessToken accessRow = new AppAccessToken();
        accessRow.setUserId(account.getId());
        accessRow.setTokenHash(TokenHasher.sha256(access));
        accessRow.setExpiresAt(now.plus(ACCESS_MINUTES, ChronoUnit.MINUTES));
        accessTokens.save(accessRow);
        AppRefreshToken refreshRow = new AppRefreshToken();
        refreshRow.setUserId(account.getId());
        refreshRow.setTokenHash(TokenHasher.sha256(refresh));
        refreshRow.setExpiresAt(now.plus(REFRESH_DAYS, ChronoUnit.DAYS));
        refreshTokens.save(refreshRow);
        Map<String, Object> body = new LinkedHashMap<>();
        body.put("accessToken", access);
        body.put("refreshToken", refresh);
        body.put("tokenType", "Bearer");
        body.put("expiresIn", ACCESS_MINUTES * 60);
        body.put("username", account.getUsername());
        return body;
    }

    private static PendingRegistration toPending(AppPendingRegistration row) {
        PendingRegistration pending = new PendingRegistration();
        pending.setUsername(row.getUsername());
        pending.setPasswordHash(row.getPasswordHash());
        pending.setEmail(row.getEmail());
        pending.setTelegramUsername(row.getTelegramUsername());
        pending.setCodeHash(row.getCodeHash());
        pending.setExpiresAt(row.getExpiresAt());
        return pending;
    }
}
