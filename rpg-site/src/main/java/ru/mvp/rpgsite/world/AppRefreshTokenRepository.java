package ru.mvp.rpgsite.world;

import java.time.Instant;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface AppRefreshTokenRepository extends JpaRepository<AppRefreshToken, Long> {
    Optional<AppRefreshToken> findByTokenHash(String tokenHash);

    void deleteByUserId(Long userId);

    void deleteByTokenHash(String tokenHash);

    void deleteByExpiresAtBefore(Instant instant);
}
