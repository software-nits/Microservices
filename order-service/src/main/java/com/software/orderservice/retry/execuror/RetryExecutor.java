package com.software.orderservice.retry.execuror;

import com.software.orderservice.retry.constants.RetryStrategyType;
import com.software.orderservice.retry.strategy.RetryStrategy;
import org.springframework.stereotype.Component;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.function.Supplier;

@Component
public class RetryExecutor {
    private final Map<String, RetryStrategy> retryStrategyMap;

    public RetryExecutor(Map<String, RetryStrategy> retryStrategyMap) {
        this.retryStrategyMap = retryStrategyMap;
    }

    public <T> T executeRetry(Supplier<T> supplier, RetryStrategyType retryStrategyType) {
        int attempts = 0;
        while (true) {
            try {
                System.out.println("Executing attempt: " + attempts+1);
                return supplier.get();
            }catch (Exception exception) {
                RetryStrategy retryStrategy = retryStrategyMap.get(retryStrategyType.name());
                if (retryStrategy == null || !retryStrategy.shouldRetry(attempts, exception)) {
                    throw new RuntimeException("All retry attempts failed", exception);
                }
                try {
                    Thread.sleep(retryStrategy.getDelayBetweenRetries(attempts++));
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                    throw new RuntimeException("Retry interrupted", e);
                }
            }
        }
    }
}
