package ru.mvp.rpgsite.user;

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
@Table(name = "users")
public class UserAccount {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, length = 32)
    private String username;

    @Column(name = "password_hash", nullable = false, length = 100)
    private String passwordHash;

    @Column(length = 255)
    private String email;

    @Column(name = "email_verified", nullable = false)
    private boolean emailVerified;

    @Column(name = "telegram_id")
    private Long telegramId;

    @Column(name = "telegram_username", length = 64)
    private String telegramUsername;

    @Column(nullable = false, length = 16)
    private String role = "USER";

    @Column(name = "can_assign_admins", nullable = false)
    private boolean canAssignAdmins;

    @Column(name = "turns_balance", nullable = false)
    private int turnsBalance;

    @Column(name = "card_game_access", nullable = false)
    private boolean cardGameAccess;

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

    public Long getId() {
        return id;
    }

    public String getUsername() {
        return username;
    }

    public void setUsername(String username) {
        this.username = username;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public void setPasswordHash(String passwordHash) {
        this.passwordHash = passwordHash;
    }

    public String getEmail() {
        return email;
    }

    public void setEmail(String email) {
        this.email = email;
    }

    public boolean isEmailVerified() {
        return emailVerified;
    }

    public void setEmailVerified(boolean emailVerified) {
        this.emailVerified = emailVerified;
    }

    public Long getTelegramId() {
        return telegramId;
    }

    public void setTelegramId(Long telegramId) {
        this.telegramId = telegramId;
    }

    public String getTelegramUsername() {
        return telegramUsername;
    }

    public void setTelegramUsername(String telegramUsername) {
        this.telegramUsername = telegramUsername;
    }

    public String getRole() {
        return role;
    }

    public void setRole(String role) {
        this.role = role;
    }

    public boolean isCanAssignAdmins() {
        return canAssignAdmins;
    }

    public void setCanAssignAdmins(boolean canAssignAdmins) {
        this.canAssignAdmins = canAssignAdmins;
    }

    public boolean isAdmin() {
        return "ADMIN".equals(role);
    }

    public int getTurnsBalance() {
        return turnsBalance;
    }

    public void setTurnsBalance(int turnsBalance) {
        this.turnsBalance = turnsBalance;
    }

    public boolean isCardGameAccess() {
        return cardGameAccess;
    }

    public void setCardGameAccess(boolean cardGameAccess) {
        this.cardGameAccess = cardGameAccess;
    }

    public Instant getCreatedAt() {
        return createdAt;
    }
}
