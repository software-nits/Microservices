package com.software.orderservice.offer.exception;

public class OfferDependencyException extends RuntimeException {
    public OfferDependencyException(String message) {
        super(message);
    }

    public OfferDependencyException(String message, Throwable cause) {
        super(message, cause);
    }
}
