package ru.mvp.rpgsite.user;

import org.springframework.security.core.userdetails.User;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.security.core.userdetails.UserDetailsService;
import org.springframework.security.core.userdetails.UsernameNotFoundException;
import org.springframework.stereotype.Service;

@Service
public class AccountUserDetailsService implements UserDetailsService {

    private final UserAccountRepository users;

    public AccountUserDetailsService(UserAccountRepository users) {
        this.users = users;
    }

    @Override
    public UserDetails loadUserByUsername(String login) throws UsernameNotFoundException {
        String value = login == null ? "" : login.trim();
        UserAccount account = users.findByUsernameIgnoreCase(value)
                .or(() -> users.findByEmailIgnoreCase(value).filter(UserAccount::isEmailVerified))
                .or(() -> findByTelegram(value))
                .orElseThrow(() -> new UsernameNotFoundException("Пользователь не найден"));
        if ("Тренировка".equalsIgnoreCase(account.getUsername())) {
            throw new UsernameNotFoundException("Пользователь не найден");
        }
        var builder = User.withUsername(account.getUsername())
                .password(account.getPasswordHash())
                .roles("USER");
        if (account.isAdmin()) {
            builder.roles("USER", "ADMIN");
        }
        return builder.build();
    }

    private java.util.Optional<UserAccount> findByTelegram(String login) {
        try {
            return users.findByTelegramUsernameIgnoreCase(TelegramUsername.normalize(login));
        } catch (RuntimeException ex) {
            return java.util.Optional.empty();
        }
    }
}
