package com.software.orderservice.offer.service;
//
//import com.software.orderservice.offer.dto.UserEligibility;
//import com.software.orderservice.offer.model.OfferCampaign;
//import com.software.orderservice.offer.repository.OfferCampaignRepository;
//import org.junit.jupiter.api.BeforeEach;
//import org.junit.jupiter.api.Test;
//import org.junit.jupiter.api.extension.ExtendWith;
//import org.mockito.InjectMocks;
//import org.mockito.Mock;
//import org.mockito.junit.jupiter.MockitoExtension;
//import org.springframework.web.client.RestTemplate;
//
//import java.math.BigDecimal;
//import java.util.List;
//
//import static org.junit.jupiter.api.Assertions.assertEquals;
//import static org.mockito.Mockito.mock;
//import static org.mockito.Mockito.verifyNoInteractions;
//import static org.mockito.Mockito.when;
//
//@ExtendWith(MockitoExtension.class)
class OfferServiceTest {
//    @Mock
//    private OfferCampaignRepository campaignRepository;
//    @Mock
//    private RestTemplate restTemplate;
//    @InjectMocks
//    private OfferService offerService;
//
//    @BeforeEach
//    void setUp() {
////        campaignRepository = mock(OfferCampaignRepository.class);
////        restTemplate = mock(RestTemplate.class);
////        offerService = new OfferService(campaignRepository, restTemplate,
////                "http://service-y/user/{userId}/eligibility", 30, 1000);
//    }
//
//    @Test
//    void returnsOnlyCurrentlyActiveCampaignsMatchingUserEligibility() {
//        OfferCampaign eligible = campaign("debit-offer", "debit", "50000");
//        OfferCampaign wrongCard = campaign("credit-offer", "credit", null);
//        OfferCampaign insufficientSpend = campaign("high-spend-offer", null, "100000");
//        when(campaignRepository.findByActiveTrue()).thenReturn(
//                List.of(eligible, wrongCard, insufficientSpend));
//        offerService.refreshCampaigns();
//
//        UserEligibility eligibility = new UserEligibility();
//        eligibility.setCardType("debit");
//        eligibility.setPastPurchasedAmount(new BigDecimal("75000"));
//        when(restTemplate.getForObject(
//                "http://service-y/user/{userId}/eligibility", UserEligibility.class, 42L))
//                .thenReturn(eligibility);
//
//        var offers = offerService.getApplicableOffers(42L, "product-1");
//
//        assertEquals(1, offers.size());
//        assertEquals("debit-offer", offers.get(0).title());
//    }
//
//    @Test
//    void doesNotCallEligibilityServiceWhenProductHasNoCampaigns() {
//        when(campaignRepository.findByActiveTrue()).thenReturn(List.of());
//        offerService.refreshCampaigns();
//
//        assertEquals(List.of(), offerService.getApplicableOffers(42L, "product-1"));
//        verifyNoInteractions(restTemplate);
//    }
//
//    private OfferCampaign campaign(String title, String cardType, String minimumAmount) {
//        OfferCampaign campaign = new OfferCampaign();
//        campaign.setProductId("product-1");
//        campaign.setOfferType("bank-discount");
//        campaign.setTitle(title);
//        campaign.setRequiredCardType(cardType);
//        campaign.setMinimumPastPurchasedAmount(
//                minimumAmount == null ? null : new BigDecimal(minimumAmount));
//        campaign.setActive(true);
//        return campaign;
//    }
}
