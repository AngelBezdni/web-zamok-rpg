package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerDeckCardRepository extends JpaRepository<PlayerDeckCard, PlayerDeckCard.Key> {
    List<PlayerDeckCard> findByUserIdOrderBySlotAsc(Long userId);
    void deleteByUserId(Long userId);
}
