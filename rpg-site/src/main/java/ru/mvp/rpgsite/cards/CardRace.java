package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "card_races")
public class CardRace {

    @Id
    @Column(length = 16)
    private String code;

    @Column(nullable = false, length = 40)
    private String name;

    @Column(nullable = false, length = 80)
    private String style;

    @Column(name = "strength_note", nullable = false, length = 160)
    private String strengthNote;

    @Column(name = "weakness_note", nullable = false, length = 160)
    private String weaknessNote;

    public String getCode() { return code; }
    public void setCode(String code) { this.code = code; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getStyle() { return style; }
    public void setStyle(String style) { this.style = style; }
    public String getStrengthNote() { return strengthNote; }
    public void setStrengthNote(String strengthNote) { this.strengthNote = strengthNote; }
    public String getWeaknessNote() { return weaknessNote; }
    public void setWeaknessNote(String weaknessNote) { this.weaknessNote = weaknessNote; }
}
