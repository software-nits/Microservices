package com.software.orderservice;

import com.software.orderservice.constants.Constant;
import com.software.orderservice.offer.dto.ApplicableOffer;
import com.software.orderservice.offer.dto.UserEligibility;
import com.software.orderservice.offer.exception.OfferDependencyException;
import com.software.orderservice.offer.model.OfferCampaign;
import com.software.orderservice.orderclien.ProductFeignClient;
import com.software.orderservice.orderclien.ProducerClient;
import com.software.orderservice.repository.OrderRepository;
import com.software.orderservice.offer.repository.OfferCampaignRepository;
import com.software.orderservice.retry.constants.RetryStrategyType;
import org.junit.jupiter.api.Test;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;

import java.math.BigDecimal;
import java.time.Instant;

import static org.junit.jupiter.api.Assertions.*;

class ContractsAndValuesTest {
    @Test
    void feignClientsExposeExpectedHttpContracts() throws NoSuchMethodException {
        assertEquals("PRODUCER-SERVICE",
                ProducerClient.class.getAnnotation(FeignClient.class).name());
        assertEquals("PRODUCT-SERVICE",
                ProductFeignClient.class.getAnnotation(FeignClient.class).name());
        assertEquals("producer/order-event", ProducerClient.class
                .getMethod("produceOrderEvent", com.software.orderservice.dto.OrderEvent.class)
                .getAnnotation(PostMapping.class).value()[0]);
        assertEquals("api/product/by-name/{name}", ProductFeignClient.class
                .getMethod("getProductByName", String.class)
                .getAnnotation(GetMapping.class).value()[0]);
    }

    @Test
    void repositoriesExtendJpaRepositoryAndDeclareDomainLookups() throws NoSuchMethodException {
        assertTrue(JpaRepository.class.isAssignableFrom(OrderRepository.class));
        assertTrue(JpaRepository.class.isAssignableFrom(OfferCampaignRepository.class));
        assertEquals("findByproductName", OrderRepository.class
                .getMethod("findByproductName", String.class).getName());
        assertEquals("findByActiveTrue", OfferCampaignRepository.class
                .getMethod("findByActiveTrue").getName());
    }

    @Test
    void offerModelsAndEligibilityExposeConfiguredValues() {
        OfferCampaign campaign = new OfferCampaign();
        Instant start = Instant.parse("2026-01-01T00:00:00Z");
        Instant end = Instant.parse("2026-02-01T00:00:00Z");
        campaign.setProductId("product-1");
        campaign.setOfferType("discount");
        campaign.setTitle("Welcome");
        campaign.setDescription("First purchase");
        campaign.setRequiredCardType("debit");
        campaign.setMinimumPastPurchasedAmount(new BigDecimal("100.00"));
        campaign.setActive(true);
        campaign.setStartsAt(start);
        campaign.setEndsAt(end);

        assertEquals("product-1", campaign.getProductId());
        assertEquals("discount", campaign.getOfferType());
        assertEquals("Welcome", campaign.getTitle());
        assertEquals("First purchase", campaign.getDescription());
        assertEquals("debit", campaign.getRequiredCardType());
        assertEquals(new BigDecimal("100.00"), campaign.getMinimumPastPurchasedAmount());
        assertTrue(campaign.isActive());
        assertEquals(start, campaign.getStartsAt());
        assertEquals(end, campaign.getEndsAt());

        UserEligibility eligibility = new UserEligibility();
        eligibility.setCardType("debit");
        eligibility.setPastPurchasedAmount(new BigDecimal("125.00"));
        assertEquals("debit", eligibility.getCardType());
        assertEquals(new BigDecimal("125.00"), eligibility.getPastPurchasedAmount());
        ApplicableOffer offer = new ApplicableOffer(1L, "discount", "Welcome", "First purchase");
        assertEquals(1L, offer.campaignId());
        assertEquals("discount", offer.offerType());
        assertEquals("Welcome", offer.title());
        assertEquals("First purchase", offer.description());
    }

    @Test
    void retryTypeAndSharedTopicConstantAreAvailable() {
        assertArrayEquals(new RetryStrategyType[]{
                RetryStrategyType.EXPONENTIAL_BACKOFF, RetryStrategyType.FIXED_DELAY
        }, RetryStrategyType.values());
        assertEquals("order-topic", Constant.TOPIC_NAME);
    }

    @Test
    void offerDependencyExceptionPreservesMessageAndCause() {
        IllegalStateException cause = new IllegalStateException("database offline");
        OfferDependencyException exception = new OfferDependencyException("offer unavailable", cause);

        assertEquals("offer unavailable", exception.getMessage());
        assertSame(cause, exception.getCause());
    }
}
