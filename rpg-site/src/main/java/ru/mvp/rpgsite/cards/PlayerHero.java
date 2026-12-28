package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "player_heroes")
public class PlayerHero {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "skill_points", nullable = false)
    private int skillPoints = 1;

    @Column(name = "blade_rank", nullable = false)
    private int bladeRank;

    @Column(name = "ward_rank", nullable = false)
    private int wardRank;

    @Column(name = "will_rank", nullable = false)
    private int willRank;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public int getSkillPoints() { return skillPoints; }
    public void setSkillPoints(int skillPoints) { this.skillPoints = skillPoints; }
    public int getBladeRank() { return bladeRank; }
    public void setBladeRank(int bladeRank) { this.bladeRank = bladeRank; }
    public int getWardRank() { return wardRank; }
    public void setWardRank(int wardRank) { this.wardRank = wardRank; }
    public int getWillRank() { return willRank; }
    public void setWillRank(int willRank) { this.willRank = willRank; }
}
