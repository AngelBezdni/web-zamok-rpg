package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface SpellCatalogRepository extends JpaRepository<SpellCatalog, Long> {
    java.util.Optional<SpellCatalog> findByCode(String code);
    List<SpellCatalog> findByActiveTrueOrderByManaCostAscNameAsc();
    List<SpellCatalog> findByActiveTrueAndDropEnabledTrueOrderByManaCostAscNameAsc();
    List<SpellCatalog> findAllByOrderByManaCostAscNameAsc();
}
