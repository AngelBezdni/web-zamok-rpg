package ru.mvp.rpgsite.token;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TelegramBindCodeRepository extends JpaRepository<TelegramBindCode, Long> {

    Optional<TelegramBindCode> findByCodeAndUsedAtIsNull(String code);
}
