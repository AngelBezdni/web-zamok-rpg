package ru.mvp.rpgsite.world;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppAccessTokenRepository extends JpaRepository<AppAccessToken, Long> {
    Optional<AppAccessToken> findByTokenHash(String tokenHash);

    void deleteByUserId(Long userId);

    void deleteByExpiresAtBefore(Instant instant);
}
