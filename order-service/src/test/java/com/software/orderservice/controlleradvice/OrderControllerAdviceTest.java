package com.software.orderservice.controlleradvice;

import com.software.orderservice.exception.OrderNotFoundException;
import com.software.orderservice.exception.TooManyRequestException;
import com.software.orderservice.offer.exception.OfferDependencyException;
import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;

import static org.junit.jupiter.api.Assertions.assertEquals;

class OrderControllerAdviceTest {
    private final OrderControllerAdvice advice = new OrderControllerAdvice();

    @Test
    void mapsMissingOrderToMessage() {
        assertEquals("missing", advice.userNotFoundException(new OrderNotFoundException("missing")));
    }

    @Test
    void mapsTooManyRequestsTo429() {
        ResponseEntity<String> response =
                advice.userNotFoundException(new TooManyRequestException("slow down"));

        assertEquals(HttpStatus.TOO_MANY_REQUESTS, response.getStatusCode());
        assertEquals("slow down", response.getBody());
    }

    @Test
    void mapsOfferDependencyFailureTo503() {
        ResponseEntity<String> response =
                advice.offerDependencyException(new OfferDependencyException("service unavailable"));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, response.getStatusCode());
        assertEquals("service unavailable", response.getBody());
    }
}
