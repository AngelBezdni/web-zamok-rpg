package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRaceRepository extends JpaRepository<CardRace, String> {
    List<CardRace> findAllByOrderByNameAsc();
}
