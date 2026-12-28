package ru.mvp.rpgsite.cards;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import java.time.Instant;

@Entity
@Table(name = "card_match_queue")
public class CardMatchQueue {

    @Id
    @Column(name = "user_id")
    private Long userId;

    @Column(name = "queued_at", nullable = false)
    private Instant queuedAt = Instant.now();

    @Column(name = "challenge_user_id")
    private Long challengeUserId;

    public Long getUserId() { return userId; }
    public void setUserId(Long userId) { this.userId = userId; }
    public Instant getQueuedAt() { return queuedAt; }
    public void setQueuedAt(Instant queuedAt) { this.queuedAt = queuedAt; }
    public Long getChallengeUserId() { return challengeUserId; }
    public void setChallengeUserId(Long challengeUserId) { this.challengeUserId = challengeUserId; }
}
