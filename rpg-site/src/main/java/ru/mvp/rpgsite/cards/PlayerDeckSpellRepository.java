package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerDeckSpellRepository extends JpaRepository<PlayerDeckSpell, PlayerDeckSpell.Key> {
    List<PlayerDeckSpell> findByUserIdOrderBySlotAsc(Long userId);
    void deleteByUserId(Long userId);
}
