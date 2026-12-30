package ru.mvp.rpgsite.user;

import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Locale;
import java.util.regex.Pattern;
import org.springframework.context.annotation.Lazy;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.common.BusinessException;
import ru.mvp.rpgsite.common.TokenHasher;
import ru.mvp.rpgsite.config.AppProperties;
import ru.mvp.rpgsite.mail.SmtpMailService;
import ru.mvp.rpgsite.token.EmailVerificationToken;
import ru.mvp.rpgsite.token.EmailVerificationTokenRepository;
import ru.mvp.rpgsite.token.PasswordResetToken;
import ru.mvp.rpgsite.token.PasswordResetTokenRepository;
import ru.mvp.rpgsite.token.TelegramBindCode;
import ru.mvp.rpgsite.token.TelegramBindCodeRepository;
import ru.mvp.rpgsite.world.AppTokenRevoker;

@Service
public class AccountService {

    private static final Pattern USERNAME = Pattern.compile("^[A-Za-z0-9_]{3,32}$");
    private static final Pattern EMAIL = Pattern.compile("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$");

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final PasswordPolicy passwordPolicy;
    private final EmailVerificationTokenRepository emailTokens;
    private final PasswordResetTokenRepository resetTokens;
    private final TelegramBindCodeRepository bindCodes;
    private final SmtpMailService mailService;
    private final AppProperties properties;
    private final AppTokenRevoker appTokens;

    public AccountService(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            PasswordPolicy passwordPolicy,
            EmailVerificationTokenRepository emailTokens,
            PasswordResetTokenRepository resetTokens,
            TelegramBindCodeRepository bindCodes,
            SmtpMailService mailService,
            AppProperties properties,
            @Lazy AppTokenRevoker appTokens
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.passwordPolicy = passwordPolicy;
        this.emailTokens = emailTokens;
        this.resetTokens = resetTokens;
        this.bindCodes = bindCodes;
        this.mailService = mailService;
        this.properties = properties;
        this.appTokens = appTokens;
    }

    public PendingRegistration startRegistration(
            String username,
            String telegramUsername,
            String email,
            String password,
            String passwordRepeat
    ) {
        String normalizedUsername = normalizeUsername(username);
        if (!USERNAME.matcher(normalizedUsername).matches()) {
            throw new BusinessException("Логин: 3–32 символа, латиница, цифры и подчёркивание.");
        }
        String reservedAdmin = properties.getAdmin().getUsername();
        if (reservedAdmin != null && reservedAdmin.equalsIgnoreCase(normalizedUsername)) {
            throw new BusinessException("Этот логин зарезервирован.");
        }
        if (users.existsByUsernameIgnoreCase(normalizedUsername)) {
            throw new BusinessException("Этот логин уже занят. Войдите или выберите другой.");
        }
        String normalizedTelegram = TelegramUsername.normalize(telegramUsername);
        if (users.existsByTelegramUsernameIgnoreCase(normalizedTelegram)) {
            throw new BusinessException("Этот Telegram уже указан в другом аккаунте. Войдите в него.");
        }
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null) {
            throw new BusinessException("Укажите почту. На неё придёт код подтверждения.");
        }
        ensureEmailFree(normalizedEmail, null);
        if (password == null || !password.equals(passwordRepeat)) {
            throw new BusinessException("Пароли не совпадают.");
        }
        passwordPolicy.validate(normalizedUsername, password);

        String code = TokenHasher.randomNumericCode();
        mailService.send(
                normalizedEmail,
                "Код подтверждения регистрации",
                "Код подтверждения: " + code + "\n\n"
                        + "Введите его на сайте, чтобы завершить регистрацию.\n"
                        + "Если вы не регистрировались, просто проигнорируйте это письмо."
        );

        PendingRegistration pending = new PendingRegistration();
        pending.setUsername(normalizedUsername);
        pending.setPasswordHash(passwordEncoder.encode(password));
        pending.setEmail(normalizedEmail);
        pending.setTelegramUsername(normalizedTelegram);
        pending.setCodeHash(TokenHasher.sha256(code));
        pending.setExpiresAt(Instant.now().plus(properties.getTokens().getEmailCodeTtlMinutes(), ChronoUnit.MINUTES));
        return pending;
    }

    public void resendRegistrationCode(PendingRegistration pending) {
        if (pending == null) {
            throw new BusinessException("Сначала заполните форму регистрации.");
        }
        ensureRegistrationFree(pending);
        String code = TokenHasher.randomNumericCode();
        mailService.send(
                pending.getEmail(),
                "Код подтверждения регистрации",
                "Новый код подтверждения: " + code + "\n\nВведите его на сайте, чтобы завершить регистрацию."
        );
        pending.setCodeHash(TokenHasher.sha256(code));
        pending.setExpiresAt(Instant.now().plus(properties.getTokens().getEmailCodeTtlMinutes(), ChronoUnit.MINUTES));
    }

    @Transactional
    public UserAccount completeRegistration(PendingRegistration pending, String code) {
        if (pending == null) {
            throw new BusinessException("Сначала заполните форму регистрации.");
        }
        if (pending.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Код устарел. Запросите новый.");
        }
        if (code == null || !pending.getCodeHash().equals(TokenHasher.sha256(code.trim()))) {
            throw new BusinessException("Неверный код подтверждения.");
        }
        ensureRegistrationFree(pending);

        UserAccount account = new UserAccount();
        account.setUsername(pending.getUsername());
        account.setPasswordHash(pending.getPasswordHash());
        account.setEmail(pending.getEmail());
        account.setEmailVerified(true);
        account.setTelegramUsername(pending.getTelegramUsername());
        account.setRole("USER");
        account.setCanAssignAdmins(false);
        return users.save(account);
    }

    @Transactional(readOnly = true)
    public UserAccount requireByUsername(String username) {
        return users.findByUsernameIgnoreCase(username)
                .orElseThrow(() -> new BusinessException("Аккаунт не найден."));
    }

    @Transactional(readOnly = true)
    public UserAccount requireByTelegramUsername(String telegramUsername) {
        String normalized = TelegramUsername.normalize(telegramUsername);
        return users.findByTelegramUsernameIgnoreCase(normalized)
                .orElseThrow(() -> new BusinessException("Пользователь с таким Telegram не найден."));
    }

    @Transactional(readOnly = true)
    public UserAccount requireByTelegramId(Long telegramId) {
        return users.findByTelegramId(telegramId)
                .orElseThrow(() -> new BusinessException("Пользователь с таким Telegram ID не найден."));
    }

    @Transactional
    public void requestEmailBind(String username, String email) {
        UserAccount account = requireByUsername(username);
        String normalizedEmail = normalizeEmail(email);
        if (normalizedEmail == null) {
            throw new BusinessException("Укажите почту.");
        }
        ensureEmailFree(normalizedEmail, account.getId());
        String code = TokenHasher.randomNumericCode();
        mailService.send(
                normalizedEmail,
                "Код подтверждения почты",
                "Код подтверждения для аккаунта " + account.getUsername() + ": " + code
        );
        EmailVerificationToken token = new EmailVerificationToken();
        token.setUser(account);
        token.setNewEmail(normalizedEmail);
        token.setTokenHash(TokenHasher.sha256(account.getId() + ":" + code));
        token.setExpiresAt(Instant.now().plus(properties.getTokens().getEmailCodeTtlMinutes(), ChronoUnit.MINUTES));
        emailTokens.save(token);
    }

    @Transactional
    public void confirmEmail(String username, String code) {
        UserAccount account = requireByUsername(username);
        if (code == null || code.isBlank()) {
            throw new BusinessException("Введите код из письма.");
        }
        EmailVerificationToken token = emailTokens
                .findByTokenHash(TokenHasher.sha256(account.getId() + ":" + code.trim()))
                .orElseThrow(() -> new BusinessException("Неверный код подтверждения."));
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Код устарел. Запросите новый в профиле.");
        }
        ensureEmailFree(token.getNewEmail(), account.getId());
        account.setEmail(token.getNewEmail());
        account.setEmailVerified(true);
        token.setUsedAt(Instant.now());
    }

    @Transactional
    public void requestPasswordReset(String loginOrEmail) {
        if (loginOrEmail == null || loginOrEmail.isBlank()) {
            return;
        }
        String value = loginOrEmail.trim();
        users.findByUsernameIgnoreCase(value)
                .or(() -> users.findByEmailIgnoreCase(value))
                .or(() -> findByTelegramQuietly(value))
                .filter(UserAccount::isEmailVerified)
                .ifPresent(this::issuePasswordReset);
    }

    @Transactional
    public void resetPassword(String rawToken, String password, String passwordRepeat) {
        PasswordResetToken token = resetTokens.findByTokenHash(TokenHasher.sha256(rawToken))
                .orElseThrow(() -> new BusinessException("Ссылка сброса недействительна."));
        if (token.getUsedAt() != null || token.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Ссылка сброса устарела. Запросите новую.");
        }
        if (password == null || !password.equals(passwordRepeat)) {
            throw new BusinessException("Пароли не совпадают.");
        }
        UserAccount account = token.getUser();
        passwordPolicy.validate(account.getUsername(), password);
        account.setPasswordHash(passwordEncoder.encode(password));
        token.setUsedAt(Instant.now());
        appTokens.revokeAll(account.getId());
    }

    @Transactional
    public void changePassword(String username, String currentPassword, String newPassword, String repeat) {
        UserAccount account = requireByUsername(username);
        if (!passwordEncoder.matches(currentPassword, account.getPasswordHash())) {
            throw new BusinessException("Текущий пароль указан неверно.");
        }
        if (newPassword == null || !newPassword.equals(repeat)) {
            throw new BusinessException("Новые пароли не совпадают.");
        }
        passwordPolicy.validate(account.getUsername(), newPassword);
        account.setPasswordHash(passwordEncoder.encode(newPassword));
        appTokens.revokeAll(account.getId());
    }

    @Transactional
    public void setTelegramUsername(String username, String telegramUsername) {
        UserAccount account = requireByUsername(username);
        String normalized = TelegramUsername.normalize(telegramUsername);
        users.findByTelegramUsernameIgnoreCase(normalized).ifPresent(existing -> {
            if (!existing.getId().equals(account.getId())) {
                throw new BusinessException("Этот Telegram уже указан в другом аккаунте.");
            }
        });
        account.setTelegramUsername(normalized);
    }

    @Transactional
    public String createTelegramBindCode(String username) {
        UserAccount account = requireByUsername(username);
        if (account.getTelegramUsername() == null) {
            throw new BusinessException("Сначала укажите логин Telegram в формате @goodsweetie.");
        }
        if (account.getTelegramId() != null) {
            throw new BusinessException("Telegram уже привязан к этому аккаунту.");
        }
        TelegramBindCode bindCode = new TelegramBindCode();
        bindCode.setUser(account);
        bindCode.setCode(TokenHasher.randomBindCode());
        bindCode.setExpiresAt(Instant.now().plus(properties.getTelegram().getCodeTtlMinutes(), ChronoUnit.MINUTES));
        bindCodes.save(bindCode);
        return bindCode.getCode();
    }

    @Transactional
    public void bindTelegram(String code, long telegramId, String telegramUsername) {
        TelegramBindCode bindCode = bindCodes.findByCodeAndUsedAtIsNull(code.trim().toUpperCase(Locale.ROOT))
                .orElseThrow(() -> new BusinessException("Код привязки не найден или уже использован."));
        if (bindCode.getExpiresAt().isBefore(Instant.now())) {
            throw new BusinessException("Код привязки устарел. Создайте новый в профиле.");
        }
        UserAccount account = bindCode.getUser();
        if (account.getTelegramId() != null) {
            throw new BusinessException("К этому аккаунту Telegram уже привязан.");
        }
        users.findByTelegramId(telegramId).ifPresent(existing -> {
            throw new BusinessException("Этот Telegram уже привязан к другому аккаунту. Войдите в него, второй аккаунт не создавайте.");
        });
        if (telegramUsername != null && !telegramUsername.isBlank()) {
            String normalized = TelegramUsername.normalize(telegramUsername);
            if (account.getTelegramUsername() != null && !account.getTelegramUsername().equalsIgnoreCase(normalized)) {
                throw new BusinessException("Этот Telegram не совпадает с логином, указанным при регистрации.");
            }
            account.setTelegramUsername(normalized);
        }
        account.setTelegramId(telegramId);
        bindCode.setUsedAt(Instant.now());
    }

    @Transactional
    public void unbindTelegram(String username) {
        UserAccount account = requireByUsername(username);
        account.setTelegramId(null);
    }

    private void issuePasswordReset(UserAccount account) {
        String raw = TokenHasher.randomToken();
        PasswordResetToken token = new PasswordResetToken();
        token.setUser(account);
        token.setTokenHash(TokenHasher.sha256(raw));
        token.setExpiresAt(Instant.now().plus(properties.getTokens().getResetTtlMinutes(), ChronoUnit.MINUTES));
        resetTokens.save(token);
        String link = properties.getPublicUrl() + "/reset-password?token=" + raw;
        mailService.send(account.getEmail(), "Сброс пароля",
                "Чтобы задать новый пароль для аккаунта " + account.getUsername() + ", откройте ссылку:\n" + link
                        + "\nЕсли вы не запрашивали сброс, просто закройте письмо. Новый аккаунт создавать не нужно.");
    }

    private void ensureRegistrationFree(PendingRegistration pending) {
        if (users.existsByUsernameIgnoreCase(pending.getUsername())) {
            throw new BusinessException("Этот логин уже занят. Войдите или выберите другой.");
        }
        if (users.existsByTelegramUsernameIgnoreCase(pending.getTelegramUsername())) {
            throw new BusinessException("Этот Telegram уже указан в другом аккаунте. Войдите в него.");
        }
        ensureEmailFree(pending.getEmail(), null);
    }

    private void ensureEmailFree(String email, Long currentUserId) {
        users.findByEmailIgnoreCase(email).ifPresent(existing -> {
            if (currentUserId == null || !existing.getId().equals(currentUserId)) {
                throw new BusinessException("Эта почта уже привязана к другому аккаунту. Войдите в него или восстановите пароль.");
            }
        });
    }

    private java.util.Optional<UserAccount> findByTelegramQuietly(String value) {
        try {
            return users.findByTelegramUsernameIgnoreCase(TelegramUsername.normalize(value));
        } catch (BusinessException ex) {
            return java.util.Optional.empty();
        }
    }

    private String normalizeUsername(String username) {
        return username == null ? "" : username.trim();
    }

    private String normalizeEmail(String email) {
        if (email == null || email.isBlank()) {
            return null;
        }
        String normalized = email.trim().toLowerCase(Locale.ROOT);
        if (!EMAIL.matcher(normalized).matches()) {
            throw new BusinessException("Укажите корректную почту.");
        }
        return normalized;
    }
}
