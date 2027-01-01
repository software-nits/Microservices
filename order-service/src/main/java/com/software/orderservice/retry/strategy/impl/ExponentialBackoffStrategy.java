package com.software.orderservice.retry.strategy.impl;

import com.software.orderservice.exception.OrderNotFoundException;
import com.software.orderservice.retry.strategy.RetryStrategy;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

@Service("EXPONENTIAL_BACKOFF")
public class ExponentialBackoffStrategy implements RetryStrategy {

    @Value("${retry.initial-delay:1000}")
    private long initialDelay;
    @Value("${retry.max-attempts:3}")
    private int maxAttempts;

    @Override
    public boolean shouldRetry(int retryAttempts, Exception exception) {
        if (retryAttempts == maxAttempts) {
            // call recover method
            System.out.println("Exponential backoff attempts exceeded");
            return false;
        }
        return maxAttempts > 0 && retryAttempts < maxAttempts && ( exception instanceof TimeoutException || exception instanceof IOException || exception instanceof OrderNotFoundException);
    }

    @Override
    public long getDelayBetweenRetries(int retryAttempts) {
        return initialDelay + (long) Math.pow(2, retryAttempts-1);
    }
}
