package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card_rewards")
public class CardReward {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "battle_id", nullable = false)
    private Long battleId;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "catalog_id")
    private Long catalogId;

    @Column(name = "player_card_id")
    private Long playerCardId;

    @Column(name = "offer_catalog_ids", length = 80)
    private String offerCatalogIds;

    @Column(name = "chosen_slot")
    private Integer chosenSlot;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt = Instant.now();

    public Long getId() { return id; }
    public Long getBattleId() { return battleId; }
    public void setBattleId(Long battleId) { this.battleId = battleId; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }
    public Long getPlayerCardId() { return playerCardId; }
    public void setPlayerCardId(Long playerCardId) { this.playerCardId = playerCardId; }
    public String getOfferCatalogIds() { return offerCatalogIds; }
    public void setOfferCatalogIds(String offerCatalogIds) { this.offerCatalogIds = offerCatalogIds; }
    public Integer getChosenSlot() { return chosenSlot; }
    public void setChosenSlot(Integer chosenSlot) { this.chosenSlot = chosenSlot; }
}
