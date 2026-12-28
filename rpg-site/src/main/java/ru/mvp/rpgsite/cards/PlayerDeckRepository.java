package ru.mvp.rpgsite.cards;

import org.springframework.data.jpa.repository.JpaRepository;

public interface PlayerDeckRepository extends JpaRepository<PlayerDeck, Long> {
}
