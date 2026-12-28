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
@Table(name = "card_catalog")
public class CardCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(name = "race_code", nullable = false, length = 16)
    private String raceCode;

    @Column(name = "class_code", nullable = false, length = 16)
    private String classCode = "WARRIOR";

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String description;

    @Column(nullable = false, length = 16)
    private String rarity;

    @Column(nullable = false)
    private int strength;

    @Column(nullable = false)
    private int intellect;

    @Column(nullable = false)
    private int damage;

    @Column(nullable = false)
    private int durability;

    @Column(name = "drop_enabled", nullable = false)
    private boolean dropEnabled = false;

    @Column(name = "image_file", length = 120)
    private String imageFile;

    @Column(name = "image_prompt", nullable = false, columnDefinition = "TEXT")
    private String imagePrompt;

    @Column(nullable = false)
    private boolean active = true;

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
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getRaceCode() { return raceCode; }
    public void setRaceCode(String raceCode) { this.raceCode = raceCode; }
    public String getClassCode() { return classCode; }
    public void setClassCode(String classCode) { this.classCode = classCode; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
    public int getStrength() { return strength; }
    public void setStrength(int strength) { this.strength = strength; }
    public int getIntellect() { return intellect; }
    public void setIntellect(int intellect) { this.intellect = intellect; }
    public int getDamage() { return damage; }
    public void setDamage(int damage) { this.damage = damage; }
    public int getDurability() { return durability; }
    public void setDurability(int durability) { this.durability = durability; }
    public boolean isDropEnabled() { return dropEnabled; }
    public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
    public String getImageFile() { return imageFile; }
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }
    public String getImagePrompt() { return imagePrompt; }
    public void setImagePrompt(String imagePrompt) { this.imagePrompt = imagePrompt; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
}
