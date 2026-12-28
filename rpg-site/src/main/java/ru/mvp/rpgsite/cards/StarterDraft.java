package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "starter_drafts")
public class StarterDraft {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "catalog_ids", nullable = false, length = 400)
    private String catalogIds;

    @Column(name = "opened_ids", nullable = false, length = 80)
    private String openedIds = "";

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getCatalogIds() { return catalogIds; }
    public void setCatalogIds(String catalogIds) { this.catalogIds = catalogIds; }
    public String getOpenedIds() { return openedIds; }
    public void setOpenedIds(String openedIds) { this.openedIds = openedIds; }
}
