package ru.mvp.rpgsite.cards;

import jakarta.persistence.LockModeType;
import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface CardBattleRepository extends JpaRepository<CardBattle, Long> {
    Optional<CardBattle> findByPublicId(String publicId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select b from CardBattle b where b.publicId = :publicId")
    Optional<CardBattle> findByPublicIdForUpdate(@Param("publicId") String publicId);

    @Query("""
            select b from CardBattle b
            where b.status = 'ACTIVE'
              and (b.player1Id = :userId or (b.player2Id = :userId and b.practice = false))
            """)
    Optional<CardBattle> findActiveForUser(@Param("userId") Long userId);

    List<CardBattle> findTop20ByPlayer1IdOrPlayer2IdOrderByCreatedAtDesc(Long player1Id, Long player2Id);
}
