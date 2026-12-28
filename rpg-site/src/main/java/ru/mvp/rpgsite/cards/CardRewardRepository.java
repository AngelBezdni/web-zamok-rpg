package ru.mvp.rpgsite.cards;

import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRewardRepository extends JpaRepository<CardReward, Long> {
    Optional<CardReward> findByBattleId(Long battleId);

    Optional<CardReward> findFirstByUserIdAndPlayerCardIdIsNullOrderByIdDesc(Long userId);

    java.util.List<CardReward> findByUserIdOrderByIdDesc(Long userId);

    java.util.List<CardReward> findByPlayerCardId(Long playerCardId);

    java.util.List<CardReward> findByUserIdAndPlayerCardIdIsNullAndChosenSlotIsNull(Long userId);
}
