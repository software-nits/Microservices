package com.software.orderservice.controller;

import com.software.orderservice.offer.dto.ApplicableOffer;
import com.software.orderservice.offer.service.OfferService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class OfferControllerTest {
    @Mock
    private OfferService offerService;
    @InjectMocks
    private OfferController controller;

    @Test
    void delegatesApplicableOfferLookup() {
        List<ApplicableOffer> expected = List.of(new ApplicableOffer(1L, "discount", "Welcome", "10% off"));
        when(offerService.getApplicableOffers(42L, "product-1")).thenReturn(expected);

        assertEquals(expected, controller.getApplicableOffers(42L, "product-1"));
        verify(offerService).getApplicableOffers(42L, "product-1");
    }
}
