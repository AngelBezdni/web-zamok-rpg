package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardOrderRequestRepository extends JpaRepository<CardOrderRequest, Long> {
    List<CardOrderRequest> findByUserIdOrderByCreatedAtDesc(Long userId);
    List<CardOrderRequest> findAllByOrderByCreatedAtDesc();
}
