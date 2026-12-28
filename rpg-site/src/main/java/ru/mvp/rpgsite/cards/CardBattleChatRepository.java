package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardBattleChatRepository extends JpaRepository<CardBattleChat, Long> {
    List<CardBattleChat> findTop80ByBattleIdOrderByIdAsc(Long battleId);
}
