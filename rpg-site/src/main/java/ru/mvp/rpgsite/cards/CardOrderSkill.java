package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "card_order_skills")
public class CardOrderSkill {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "request_id", nullable = false)
    private Long requestId;

    @Column(nullable = false)
    private int slot;

    @Column(nullable = false, length = 80)
    private String name;

    @Column(name = "effect_kind", nullable = false, length = 16)
    private String effectKind;

    @Column(name = "action_text", nullable = false, columnDefinition = "TEXT")
    private String actionText;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String requirements;

    @Column(nullable = false)
    private int power;

    @Column(name = "duration_turns", nullable = false)
    private int durationTurns;

    @Column(name = "mana_cost", nullable = false)
    private int manaCost;

    public Long getId() { return id; }
    public Long getRequestId() { return requestId; }
    public void setRequestId(Long requestId) { this.requestId = requestId; }
    public int getSlot() { return slot; }
    public void setSlot(int slot) { this.slot = slot; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getEffectKind() { return effectKind; }
    public void setEffectKind(String effectKind) { this.effectKind = effectKind; }
    public String getActionText() { return actionText; }
    public void setActionText(String actionText) { this.actionText = actionText; }
    public String getRequirements() { return requirements; }
    public void setRequirements(String requirements) { this.requirements = requirements; }
    public int getPower() { return power; }
    public void setPower(int power) { this.power = power; }
    public int getDurationTurns() { return durationTurns; }
    public void setDurationTurns(int durationTurns) { this.durationTurns = durationTurns; }
    public int getManaCost() { return manaCost; }
    public void setManaCost(int manaCost) { this.manaCost = manaCost; }
}
