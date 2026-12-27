package ru.mvp.rpgsite.user;

import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;
import ru.mvp.rpgsite.config.AppProperties;

@Component
public class AdminBootstrap implements ApplicationRunner {

    private final UserAccountRepository users;
    private final PasswordEncoder passwordEncoder;
    private final AppProperties properties;

    public AdminBootstrap(
            UserAccountRepository users,
            PasswordEncoder passwordEncoder,
            AppProperties properties
    ) {
        this.users = users;
        this.passwordEncoder = passwordEncoder;
        this.properties = properties;
    }

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        String username = properties.getAdmin().getUsername();
        String password = properties.getAdmin().getPassword();
        if (username == null || username.isBlank() || password == null || password.isBlank()) {
            return;
        }
        UserAccount admin = users.findByUsernameIgnoreCase(username).orElseGet(UserAccount::new);
        if (admin.getId() == null) {
            admin.setUsername(username);
            admin.setPasswordHash(passwordEncoder.encode(password));
            admin.setEmailVerified(false);
        }
        admin.setRole("ADMIN");
        admin.setCanAssignAdmins(true);
        users.save(admin);
    }
}
