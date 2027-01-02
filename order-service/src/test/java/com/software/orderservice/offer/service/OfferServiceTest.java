package com.software.orderservice.offer.service;

import com.software.orderservice.offer.dto.UserEligibility;
import com.software.orderservice.offer.exception.OfferDependencyException;
import com.software.orderservice.offer.model.OfferCampaign;
import com.software.orderservice.offer.repository.OfferCampaignRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.dao.DataAccessResourceFailureException;
import org.springframework.web.client.RestClientException;
import org.springframework.web.client.RestTemplate;
import org.springframework.web.server.ResponseStatusException;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
class OfferServiceTest {
    private static final String ELIGIBILITY_URL = "http://eligibility/users/{userId}";

    @Mock
    private OfferCampaignRepository campaignRepository;
    @Mock
    private RestTemplate restTemplate;

    private OfferService offerService;

    @BeforeEach
    void setUp() {
        offerService = new OfferService(campaignRepository, restTemplate, ELIGIBILITY_URL, 30, 100);
    }

    @Test
    void returnsOffersMatchingCardSpendAndCurrentDates() {
        OfferCampaign eligible = campaign("product-1", "debit", "500", null, null);
        eligible.setTitle("Debit offer");
        eligible.setOfferType("bank-discount");
        OfferCampaign wrongCard = campaign("product-1", "credit", null, null, null);
        OfferCampaign highSpend = campaign("product-1", null, "1000", null, null);
        OfferCampaign notStarted = campaign("product-1", null, null, Instant.now().plusSeconds(3600), null);
        OfferCampaign expired = campaign("product-1", null, null, null, Instant.now().minusSeconds(3600));
        when(campaignRepository.findByActiveTrue())
                .thenReturn(List.of(eligible, wrongCard, highSpend, notStarted, expired));
        offerService.refreshCampaigns();
        when(restTemplate.getForObject(eq(ELIGIBILITY_URL), eq(UserEligibility.class), eq(42L)))
                .thenReturn(eligibility("DEBIT", "750"));

        var offers = offerService.getApplicableOffers(42L, "product-1");

        assertEquals(1, offers.size());
        assertEquals("Debit offer", offers.get(0).title());
        assertEquals("bank-discount", offers.get(0).offerType());
        verify(restTemplate).getForObject(ELIGIBILITY_URL, UserEligibility.class, 42L);
    }

    @Test
    void skipsEligibilityLookupWhenProductHasNoCampaigns() {
        when(campaignRepository.findByActiveTrue()).thenReturn(List.of());
        offerService.refreshCampaigns();

        assertTrue(offerService.getApplicableOffers(42L, "product-1").isEmpty());
        verifyNoInteractions(restTemplate);
    }

    @Test
    void cachesEligibilityByUser() {
        when(campaignRepository.findByActiveTrue()).thenReturn(List.of(campaign("product-1", null, null, null, null)));
        offerService.refreshCampaigns();
        when(restTemplate.getForObject(eq(ELIGIBILITY_URL), eq(UserEligibility.class), eq(42L)))
                .thenReturn(eligibility(null, "750"));

        offerService.getApplicableOffers(42L, "product-1");
        offerService.getApplicableOffers(42L, "product-1");

        verify(restTemplate, times(1)).getForObject(ELIGIBILITY_URL, UserEligibility.class, 42L);
    }

    @Test
    void rejectsMissingOrInvalidRequestValues() {
        assertThrows(ResponseStatusException.class, () -> offerService.getApplicableOffers(null, "product-1"));
        assertThrows(ResponseStatusException.class, () -> offerService.getApplicableOffers(0L, "product-1"));
        assertThrows(ResponseStatusException.class, () -> offerService.getApplicableOffers(42L, " "));
    }

    @Test
    void wrapsEligibilityServiceFailures() {
        when(campaignRepository.findByActiveTrue()).thenReturn(List.of(campaign("product-1", null, null, null, null)));
        offerService.refreshCampaigns();
        when(restTemplate.getForObject(eq(ELIGIBILITY_URL), eq(UserEligibility.class), eq(42L)))
                .thenThrow(new RestClientException("offline"));

        OfferDependencyException failure = assertThrows(OfferDependencyException.class,
                () -> offerService.getApplicableOffers(42L, "product-1"));

        assertEquals("User eligibility service is temporarily unavailable", failure.getMessage());
        assertInstanceOf(RestClientException.class, failure.getCause());
    }

    @Test
    void rejectsIncompleteEligibilityResponse() {
        when(campaignRepository.findByActiveTrue()).thenReturn(List.of(campaign("product-1", null, null, null, null)));
        offerService.refreshCampaigns();
        when(restTemplate.getForObject(eq(ELIGIBILITY_URL), eq(UserEligibility.class), eq(42L)))
                .thenReturn(new UserEligibility());

        assertThrows(OfferDependencyException.class,
                () -> offerService.getApplicableOffers(42L, "product-1"));
    }

    @Test
    void firstCampaignRefreshFailureIsReported() {
        when(campaignRepository.findByActiveTrue())
                .thenThrow(new DataAccessResourceFailureException("database offline"));

        assertThrows(OfferDependencyException.class, offerService::refreshCampaigns);
        assertThrows(OfferDependencyException.class,
                () -> offerService.getApplicableOffers(42L, "product-1"));
    }

    @Test
    void laterRefreshFailureKeepsLastCampaignSnapshot() {
        OfferCampaign existing = campaign("product-1", null, null, null, null);
        when(campaignRepository.findByActiveTrue())
                .thenReturn(List.of(existing))
                .thenThrow(new DataAccessResourceFailureException("database offline"));
        offerService.refreshCampaigns();

        assertDoesNotThrow(offerService::refreshCampaigns);
        when(restTemplate.getForObject(eq(ELIGIBILITY_URL), eq(UserEligibility.class), eq(42L)))
                .thenReturn(eligibility(null, "10"));
        assertEquals(1, offerService.getApplicableOffers(42L, "product-1").size());
    }

    private OfferCampaign campaign(String productId, String cardType, String minimumAmount,
                                   Instant startsAt, Instant endsAt) {
        OfferCampaign campaign = new OfferCampaign();
        campaign.setProductId(productId);
        campaign.setRequiredCardType(cardType);
        campaign.setMinimumPastPurchasedAmount(
                minimumAmount == null ? null : new BigDecimal(minimumAmount));
        campaign.setStartsAt(startsAt);
        campaign.setEndsAt(endsAt);
        campaign.setOfferType("discount");
        campaign.setTitle("Offer");
        return campaign;
    }

    private UserEligibility eligibility(String cardType, String amount) {
        UserEligibility eligibility = new UserEligibility();
        eligibility.setCardType(cardType);
        eligibility.setPastPurchasedAmount(new BigDecimal(amount));
        return eligibility;
    }
}
