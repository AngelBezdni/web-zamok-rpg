package ru.mvp.rpgsite.cards;

import java.util.List;
import java.util.Optional;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerCardRepository extends JpaRepository<PlayerCard, Long> {
    List<PlayerCard> findByUserIdOrderByRatingDesc(Long userId);
    List<PlayerCard> findByUserIdOrderByIdAsc(Long userId);
    Optional<PlayerCard> findByUserIdAndCatalogId(Long userId, Long catalogId);
    Optional<PlayerCard> findByIdAndUserId(Long id, Long userId);
    List<PlayerCard> findTop50ByOrderByRatingDesc();
    long countByUserId(Long userId);
    void deleteByUserId(Long userId);
}
