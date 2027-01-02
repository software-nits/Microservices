package com.software.orderservice.retry;

import com.software.orderservice.exception.OrderNotFoundException;
import com.software.orderservice.retry.config.RetryConfiguration;
import com.software.orderservice.retry.strategy.impl.ExponentialBackoffStrategy;
import com.software.orderservice.retry.strategy.impl.FixedDelayStrategy;
import org.junit.jupiter.api.Test;
import org.springframework.test.util.ReflectionTestUtils;

import java.io.IOException;
import java.util.concurrent.TimeoutException;

import static org.junit.jupiter.api.Assertions.*;

class RetryStrategyTest {
    @Test
    void exponentialStrategyRetriesSupportedFailuresUntilMaximumAttempts() {
        ExponentialBackoffStrategy strategy = exponentialStrategy(3);

        assertTrue(strategy.shouldRetry(0, new IOException("io")));
        assertTrue(strategy.shouldRetry(1, new TimeoutException("timeout")));
        assertTrue(strategy.shouldRetry(2, new OrderNotFoundException("missing")));
        assertFalse(strategy.shouldRetry(3, new IOException("io")));
        assertFalse(strategy.shouldRetry(0, new IllegalArgumentException("invalid")));
    }

    @Test
    void exponentialDelayUsesConfiguredInitialDelayAndAttemptCount() {
        ExponentialBackoffStrategy strategy = exponentialStrategy(3);

        assertEquals(1000, strategy.getDelayBetweenRetries(0));
        assertEquals(1001, strategy.getDelayBetweenRetries(1));
        assertEquals(1002, strategy.getDelayBetweenRetries(2));
    }

    @Test
    void fixedDelayStrategyDoesNotRetryAndHasNoDelay() {
        FixedDelayStrategy strategy = new FixedDelayStrategy();

        assertFalse(strategy.shouldRetry(0, new IOException("io")));
        assertEquals(0, strategy.getDelayBetweenRetries(0));
    }

    @Test
    void retryConfigurationExposesItsProperties() {
        RetryConfiguration configuration = new RetryConfiguration();
        String[] retryable = {"java.io.IOException"};
        configuration.setEnabled(true);
        configuration.setMaxAttempts(4);
        configuration.setInitialDelay(100);
        configuration.setMaxDelay(500);
        configuration.setMultiplier(2.0);
        configuration.setJitter(true);
        configuration.setRetryableExceptions(retryable);

        assertTrue(configuration.isEnabled());
        assertEquals(4, configuration.getMaxAttempts());
        assertEquals(100, configuration.getInitialDelay());
        assertEquals(500, configuration.getMaxDelay());
        assertEquals(2.0, configuration.getMultiplier());
        assertTrue(configuration.isJitter());
        assertSame(retryable, configuration.getRetryableExceptions());
    }

    private ExponentialBackoffStrategy exponentialStrategy(int maxAttempts) {
        ExponentialBackoffStrategy strategy = new ExponentialBackoffStrategy();
        ReflectionTestUtils.setField(strategy, "initialDelay", 1000L);
        ReflectionTestUtils.setField(strategy, "maxAttempts", maxAttempts);
        return strategy;
    }
}
