package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "card_skills")
public class CardSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "catalog_id", nullable = false)
    private Long catalogId;

    @Column(nullable = false)
    private int slot;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "skill_type", nullable = false, length = 16)
    private String skillType;

    @Column(nullable = false)
    private int power;

    @Column(name = "duration_turns", nullable = false)
    private int durationTurns;

    @Column(name = "mana_cost", nullable = false)
    private int manaCost = 2;

    @Column(name = "effect_kind", nullable = false, length = 16)
    private String effectKind = "ATTACK";

    @Column(nullable = false, length = 500)
    private String description;

    public Long getId() { return id; }
    public Long getCatalogId() { return catalogId; }
    public void setCatalogId(Long catalogId) { this.catalogId = catalogId; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getSkillType() { return skillType; }
    public void setSkillType(String skillType) { this.skillType = skillType; }
    public int getPower() { return power; }
    public void setPower(int power) { this.power = power; }
    public int getDurationTurns() { return durationTurns; }
    public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
    public int getManaCost() { return manaCost; }
    public void setManaCost(int manaCost) { this.manaCost = manaCost; }
    public String getEffectKind() { return effectKind; }
    public void setEffectKind(String effectKind) { this.effectKind = effectKind; }
    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
