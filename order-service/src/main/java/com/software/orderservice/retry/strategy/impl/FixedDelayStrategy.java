package com.software.orderservice.retry.strategy.impl;

import com.software.orderservice.retry.strategy.RetryStrategy;
import org.springframework.stereotype.Service;

@Service("FIXED_DELAY")
public class FixedDelayStrategy implements RetryStrategy {
    @Override
    public boolean shouldRetry(int retryAttempts, Exception exception) {
        return false;
    }

    @Override
    public long getDelayBetweenRetries(int retryAttempts) {
        return 0;
    }
}
