package ru.mvp.rpgsite.payment;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;

@Entity
@Table(name = "products")
public class Product {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(nullable = false, unique = true, length = 32)
    private String code;

    @Column(nullable = false, length = 80)
    private String title;

    @Column(nullable = false)
    private String description;

    @Column(name = "price_stars")
    private Integer priceStars;

    @Column(name = "price_rub", nullable = false)
    private int priceRub;

    @Column(name = "duration_days", nullable = false)
    private int durationDays;

    @Column(nullable = false)
    private boolean subscription;

    @Column(nullable = false)
    private boolean active;

    @Column(name = "turns_granted", nullable = false)
    private int turnsGranted;

    @Column(name = "sort_order", nullable = false)
    private int sortOrder;

    @Column(name = "grants_card_access", nullable = false)
    private boolean grantsCardAccess;

    public Long getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getTitle() {
        return title;
    }

    public String getDescription() {
        return description;
    }

    public Integer getPriceStars() {
        return priceStars;
    }

    public int getPriceRub() {
        return priceRub;
    }

    public void setPriceRub(int priceRub) {
        this.priceRub = priceRub;
    }

    public int getDurationDays() {
        return durationDays;
    }

    public boolean isSubscription() {
        return subscription;
    }

    public boolean isActive() {
        return active;
    }

    public int getTurnsGranted() {
        return turnsGranted;
    }

    public int getSortOrder() {
        return sortOrder;
    }

    public boolean isGrantsCardAccess() {
        return grantsCardAccess;
    }
}
