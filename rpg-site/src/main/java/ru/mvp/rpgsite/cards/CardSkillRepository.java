package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardSkillRepository extends JpaRepository<CardSkill, Long> {
    List<CardSkill> findByCatalogIdOrderBySlotAsc(Long catalogId);
    void deleteByCatalogId(Long catalogId);
}
