package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardOrderSkillRepository extends JpaRepository<CardOrderSkill, Long> {
    List<CardOrderSkill> findByRequestIdOrderBySlotAsc(Long requestId);
}
