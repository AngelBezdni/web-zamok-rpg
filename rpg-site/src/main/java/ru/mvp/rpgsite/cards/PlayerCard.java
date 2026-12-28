package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_cards")
public class PlayerCard {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "catalog_id", nullable = false)
    private Long catalogId;

    @Column(nullable = false)
    private int copies = 1;

    @Column(nullable = false)
    private int stars = 1;

    @Column(nullable = false)
    private int wins;

    @Column(nullable = false)
    private int rating;

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }
    public int getStars() { return stars; }
    public void setStars(int stars) { this.stars = stars; }
    public int getWins() { return wins; }
    public void setWins(int wins) { this.wins = wins; }
    public int getRating() { return rating; }
    public void setRating(int rating) { this.rating = rating; }
}
