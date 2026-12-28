package ru.mvp.rpgsite.cards;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRewardRepository extends JpaRepository<CardReward, Long> {
    Optional<CardReward> findByBattleId(Long battleId);
}
