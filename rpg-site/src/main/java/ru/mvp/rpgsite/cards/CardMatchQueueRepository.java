package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardMatchQueueRepository extends JpaRepository<CardMatchQueue, Long> {
    List<CardMatchQueue> findByChallengeUserId(Long challengeUserId);
    Optional<CardMatchQueue> findByUserIdAndChallengeUserId(Long userId, Long challengeUserId);
}
