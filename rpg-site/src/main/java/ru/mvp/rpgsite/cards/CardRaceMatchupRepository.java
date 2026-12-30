package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface CardRaceMatchupRepository extends JpaRepository<CardRaceMatchup, CardRaceMatchup.Key> {
    Optional<CardRaceMatchup> findByAttackerCodeAndDefenderCode(String attackerCode, String defenderCode);

    List<CardRaceMatchup> findByAttackerCode(String attackerCode);

    List<CardRaceMatchup> findByDefenderCode(String defenderCode);

    List<CardRaceMatchup> findByDiceBonusGreaterThan(int diceBonus);
}
