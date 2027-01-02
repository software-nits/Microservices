package com.software.orderservice.retry;

import com.software.orderservice.retry.constants.RetryStrategyType;
import com.software.orderservice.retry.execuror.RetryExecutor;
import com.software.orderservice.retry.strategy.RetryStrategy;
import org.junit.jupiter.api.Test;

import java.util.Map;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class RetryExecutorTest {
    @Test
    void retriesUntilSupplierSucceeds() {
        AtomicInteger calls = new AtomicInteger();
        RetryStrategy strategy = strategy(true, 0);
        RetryExecutor executor = new RetryExecutor(Map.of("EXPONENTIAL_BACKOFF", strategy));

        String result = executor.executeRetry(() -> {
            if (calls.getAndIncrement() == 0) {
                throw new IllegalStateException("temporary");
            }
            return "success";
        }, RetryStrategyType.EXPONENTIAL_BACKOFF);

        assertEquals("success", result);
        assertEquals(2, calls.get());
    }

    @Test
    void wrapsFailureWhenStrategyDeclinesRetry() {
        RetryExecutor executor = new RetryExecutor(Map.of("FIXED_DELAY", strategy(false, 0)));
        IllegalArgumentException cause = new IllegalArgumentException("bad request");

        RuntimeException failure = assertThrows(RuntimeException.class,
                () -> executor.executeRetry(() -> { throw cause; }, RetryStrategyType.FIXED_DELAY));

        assertEquals("All retry attempts failed", failure.getMessage());
        assertSame(cause, failure.getCause());
    }

    @Test
    void wrapsFailureWhenStrategyIsNotRegistered() {
        RetryExecutor executor = new RetryExecutor(Map.of());

        assertThrows(RuntimeException.class, () -> executor.executeRetry(
                () -> { throw new IllegalStateException("failure"); },
                RetryStrategyType.EXPONENTIAL_BACKOFF));
    }

    @Test
    void restoresInterruptFlagWhenRetrySleepIsInterrupted() {
        RetryExecutor executor = new RetryExecutor(Map.of(
                "EXPONENTIAL_BACKOFF",
                new RetryStrategy() {
                    @Override
                    public boolean shouldRetry(int retryAttempts, Exception exception) {
                        Thread.currentThread().interrupt();
                        return true;
                    }

                    @Override
                    public long getDelayBetweenRetries(int retryAttempts) {
                        return 1;
                    }
                }));

        try {
            RuntimeException failure = assertThrows(RuntimeException.class, () -> executor.executeRetry(
                    () -> { throw new IllegalStateException("temporary"); },
                    RetryStrategyType.EXPONENTIAL_BACKOFF));
            assertEquals("Retry interrupted", failure.getMessage());
            assertTrue(Thread.currentThread().isInterrupted());
        } finally {
            Thread.interrupted();
        }
    }

    private RetryStrategy strategy(boolean shouldRetry, long delay) {
        return new RetryStrategy() {
            @Override
            public boolean shouldRetry(int retryAttempts, Exception exception) {
                return shouldRetry;
            }

            @Override
            public long getDelayBetweenRetries(int retryAttempts) {
                return delay;
            }
        };
    }
}
