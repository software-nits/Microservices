package com.software.orderservice.offer.dto;

import java.math.BigDecimal;

public class UserEligibility {
    private String cardType;
    private BigDecimal pastPurchasedAmount;

    public String getCardType() {
        return cardType;
    }

    public void setCardType(String cardType) {
        this.cardType = cardType;
    }

    public BigDecimal getPastPurchasedAmount() {
        return pastPurchasedAmount;
    }

    public void setPastPurchasedAmount(BigDecimal pastPurchasedAmount) {
        this.pastPurchasedAmount = pastPurchasedAmount;
    }
}
