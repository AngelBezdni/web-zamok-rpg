package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.IdClass;
import jakarta.persistence.Table;
import java.io.Serializable;
import java.math.BigDecimal;
import java.util.Objects;

@Entity
@Table(name = "card_race_matchups")
@IdClass(CardRaceMatchup.Key.class)
public class CardRaceMatchup {

    @Id
    @Column(name = "attacker_code", length = 16)
    private String attackerCode;

    @Id
    @Column(name = "defender_code", length = 16)
    private String defenderCode;

    @Column(nullable = false, precision = 4, scale = 2)
    private BigDecimal multiplier;

    @Column(name = "dice_bonus", nullable = false)
    private int diceBonus;

    public String getAttackerCode() { return attackerCode; }
    public void setAttackerCode(String attackerCode) { this.attackerCode = attackerCode; }
    public String getDefenderCode() { return defenderCode; }
    public void setDefenderCode(String defenderCode) { this.defenderCode = defenderCode; }
    public BigDecimal getMultiplier() { return multiplier; }
    public void setMultiplier(BigDecimal multiplier) { this.multiplier = multiplier; }
    public int getDiceBonus() { return diceBonus; }
    public void setDiceBonus(int diceBonus) { this.diceBonus = diceBonus; }

    public static class Key implements Serializable {
        private String attackerCode;
        private String defenderCode;
        public Key() {}
        public Key(String attackerCode, String defenderCode) {
            this.attackerCode = attackerCode;
            this.defenderCode = defenderCode;
        }
        @Override
        public boolean equals(Object o) {
            if (this == o) return true;
            if (!(o instanceof Key key)) return false;
            return Objects.equals(attackerCode, key.attackerCode) && Objects.equals(defenderCode, key.defenderCode);
        }
        @Override
        public int hashCode() {
            return Objects.hash(attackerCode, defenderCode);
        }
    }
}
