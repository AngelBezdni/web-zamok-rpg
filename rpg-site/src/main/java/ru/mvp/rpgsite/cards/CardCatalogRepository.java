package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardCatalogRepository extends JpaRepository<CardCatalog, Long> {
    Optional<CardCatalog> findByCode(String code);
    List<CardCatalog> findAllByOrderByRaceCodeAscNameAsc();
    List<CardCatalog> findByActiveTrueAndDropEnabledTrueAndRarity(String rarity);
    List<CardCatalog> findByActiveTrueAndDropEnabledTrue();
    List<CardCatalog> findByRaceCodeAndActiveTrueOrderByNameAsc(String raceCode);
    long countByRaceCode(String raceCode);
}
