package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerSpellRepository extends JpaRepository<PlayerSpell, Long> {
    List<PlayerSpell> findByUserIdOrderByIdAsc(Long userId);
    Optional<PlayerSpell> findByUserIdAndSpellId(Long userId, Long spellId);
    Optional<PlayerSpell> findByIdAndUserId(Long id, Long userId);
    long countByUserId(Long userId);
    void deleteByUserId(Long userId);
}
