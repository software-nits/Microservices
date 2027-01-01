package com.software.orderservice.retry.strategy;

public interface RetryStrategy {

    boolean shouldRetry(int retryAttempts, Exception exception);
    long getDelayBetweenRetries(int retryAttempts);
}
