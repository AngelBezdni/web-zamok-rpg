package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.util.Objects;

@Entity
@Table(name = "player_deck_cards")
@IdClass(PlayerDeckCard.Key.class)
public class PlayerDeckCard {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Id
    private int slot;

    @Column(name = "player_card_id", nullable = false)
    private Long playerCardId;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public Long getPlayerCardId() { return playerCardId; }
    public void setPlayerCardId(Long playerCardId) { this.playerCardId = playerCardId; }

    public static class Key implements Serializable {
        private Long userId;
        private int slot;
        public Key() {}
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key key)) return false;
            return slot == key.slot && Objects.equals(userId, key.userId);
        }
        @Override
        public int hashCode() { return Objects.hash(userId, slot); }
    }
}
