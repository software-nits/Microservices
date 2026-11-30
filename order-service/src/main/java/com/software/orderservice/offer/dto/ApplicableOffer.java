package com.software.orderservice.offer.dto;

public record ApplicableOffer(
        Long campaignId,
        String offerType,
        String title,
        String description) {
}
