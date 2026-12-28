package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_spells")
public class PlayerSpell {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "user_id", nullable = false)
    private Long userId;

    @Column(name = "spell_id", nullable = false)
    private Long spellId;

    @Column(nullable = false)
    private int copies = 1;

    public Long getId() { return id; }
    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Long getSpellId() { return spellId; }
    public void setSpellId(Long spellId) { this.spellId = spellId; }
    public int getCopies() { return copies; }
    public void setCopies(int copies) { this.copies = copies; }
}
