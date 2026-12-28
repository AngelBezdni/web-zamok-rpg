package ru.mvp.rpgsite.cards;

import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerCardRatingRepository extends JpaRepository<PlayerCardRating, Long> {
    List<PlayerCardRating> findAllByOrderByRatingDescWinsDesc();
}
