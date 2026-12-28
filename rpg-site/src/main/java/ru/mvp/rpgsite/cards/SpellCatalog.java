package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "spell_catalog")
public class SpellCatalog {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 64)
    private String code;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(nullable = false, length = 255)
    private String description;

    @Column(name = "spell_type", nullable = false, length = 16)
    private String spellType;

    @Column(nullable = false)
    private int power;

    @Column(name = "duration_turns", nullable = false)
    private int durationTurns;

    @Column(name = "mana_cost", nullable = false)
    private int manaCost;

    @Column(nullable = false, length = 16)
    private String rarity;

    @Column(nullable = false)
    private boolean active = true;

    @Column(name = "drop_enabled", nullable = false)
    private boolean dropEnabled = false;

    @Column(name = "image_file", length = 120)
    private String imageFile;

    public Long getId() { return id; }
    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
    public String getSpellType() { return spellType; }
    public void setSpellType(String spellType) { this.spellType = spellType; }
    public int getPower() { return power; }
    public void setPower(int power) { this.power = power; }
    public int getDurationTurns() { return durationTurns; }
    public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
    public int getManaCost() { return manaCost; }
    public void setManaCost(int manaCost) { this.manaCost = manaCost; }
    public String getRarity() { return rarity; }
    public void setRarity(String rarity) { this.rarity = rarity; }
    public boolean isActive() { return active; }
    public void setActive(boolean active) { this.active = active; }
    public boolean isDropEnabled() { return dropEnabled; }
    public void setDropEnabled(boolean dropEnabled) { this.dropEnabled = dropEnabled; }
    public String getImageFile() { return imageFile; }
    public void setImageFile(String imageFile) { this.imageFile = imageFile; }
}
