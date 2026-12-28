package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card_order_requests")
public class CardOrderRequest {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(nullable = false, length = 16)
    private String kind;

    @Column(nullable = false, length = 16)
    private String status = "NEW";

    @Column(nullable = false, length = 80)
    private String name;

    @Column(length = 64)
    private String code;

    @Column(name = "race_code", length = 16)
    private String raceCode;

    @Column(name = "class_code", length = 16)
    private String classCode;

    @Column(nullable = false, length = 16)
    private String rarity;

    @Column(name = "card_level", nullable = false)
    private int cardLevel;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(name = "action_text", nullable = false, columnDefinition = "TEXT")
    private String actionText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String requirements;

    @Column(nullable = false)
    private int damage;

    private Integer strength;
    private Integer intellect;
    private Integer durability;

    @Column(columnDefinition = "TEXT")
    private String appearance;

    @Column(name = "spell_type", length = 16)
    private String spellType;

    private Integer power;

    @Column(name = "duration_turns")
    private Integer durationTurns;

    @Column(name = "mana_cost")
    private Integer manaCost;

    @Column(name = "image_prompt", columnDefinition = "TEXT")
    private String imagePrompt;

    @Column(name = "admin_note", columnDefinition = "TEXT")
    private String adminNote;

    @Column(name = "catalog_id")
    private Long catalogId;

    @Column(name = "spell_id")
    private Long spellId;

    @Column(name = "created_at", nullable = false)
    private Instant createdAt;

    @Column(name = "updated_at", nullable = false)
    private Instant updatedAt;

    @PrePersist
    void onCreate() {
        Instant now = Instant.now();
        createdAt = now;
        updatedAt = now;
    }

    @PreUpdate
    void onUpdate() {
        updatedAt = Instant.now();
    }

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public String getKind() { return kind; }
    public void setKind(String kind) { this.kind = kind; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getRaceCode() { return raceCode; }
    public void setRaceCode(String raceCode) { this.raceCode = raceCode; }
    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }
    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
    public int getCardLevel() { return cardLevel; }
    public void setCardLevel(int cardLevel) { this.cardLevel = cardLevel; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getActionText() { return actionText; }
    public void setActionText(String actionText) { this.actionText = actionText; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public Integer getStrength() { return strength; }
    public void setStrength(Integer strength) { this.strength = strength; }
    public Integer getIntellect() { return intellect; }
    public void setIntellect(Integer intellect) { this.intellect = intellect; }
    public Integer getDurability() { return durability; }
    public void setDurability(Integer durability) { this.durability = durability; }
    public String getAppearance() { return appearance; }
    public void setAppearance(String appearance) { this.appearance = appearance; }
    public String getSpellType() { return spellType; }
    public void setSpellType(String spellType) { this.spellType = spellType; }
    public Integer getPower() { return power; }
    public void setPower(Integer power) { this.power = power; }
    public Integer getDurationTurns() { return durationTurns; }
    public void setDurationTurns(Integer durationTurns) { this.durationTurns = durationTurns; }
    public Integer getManaCost() { return manaCost; }
    public void setManaCost(Integer manaCost) { this.manaCost = manaCost; }
    public String getImagePrompt() { return imagePrompt; }
    public void setImagePrompt(String imagePrompt) { this.imagePrompt = imagePrompt; }
    public String getAdminNote() { return adminNote; }
    public void setAdminNote(String adminNote) { this.adminNote = adminNote; }
    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }
    public Long getSpellId() { return spellId; }
    public void setSpellId(Long spellId) { this.spellId = spellId; }
    public Instant getCreatedAt() { return createdAt; }
    public Instant getUpdatedAt() { return updatedAt; }
}
