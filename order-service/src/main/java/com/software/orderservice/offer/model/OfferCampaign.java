package com.software.orderservice.offer.model;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Index;
import jakarta.persistence.Table;

import java.math.BigDecimal;
import java.time.Instant;

@Entity
@Table(name = "offer_campaigns", indexes = {
        @Index(name = "idx_offer_campaign_active_product", columnList = "active, product_id")
})
public class OfferCampaign {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "product_id", nullable = false)
    private String productId;

    @Column(name = "offer_type", nullable = false)
    private String offerType;

    @Column(nullable = false)
    private String title;

    private String description;

    private String requiredCardType;

    @Column(precision = 19, scale = 2)
    private BigDecimal minimumPastPurchasedAmount;

    @Column(nullable = false)
    private boolean active;

    private Instant startsAt;

    private Instant endsAt;

    public Long getId() {
        return id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getOfferType() {
        return offerType;
    }

    public void setOfferType(String offerType) {
        this.offerType = offerType;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getRequiredCardType() {
        return requiredCardType;
    }

    public void setRequiredCardType(String requiredCardType) {
        this.requiredCardType = requiredCardType;
    }

    public BigDecimal getMinimumPastPurchasedAmount() {
        return minimumPastPurchasedAmount;
    }

    public void setMinimumPastPurchasedAmount(BigDecimal minimumPastPurchasedAmount) {
        this.minimumPastPurchasedAmount = minimumPastPurchasedAmount;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public Instant getStartsAt() {
        return startsAt;
    }

    public void setStartsAt(Instant startsAt) {
        this.startsAt = startsAt;
    }

    public Instant getEndsAt() {
        return endsAt;
    }

    public void setEndsAt(Instant endsAt) {
        this.endsAt = endsAt;
    }
}
