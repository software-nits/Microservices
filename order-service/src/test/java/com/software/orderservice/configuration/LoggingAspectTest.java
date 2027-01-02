package com.software.orderservice.configuration;

import org.aspectj.lang.ProceedingJoinPoint;
import org.aspectj.lang.Signature;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class LoggingAspectTest {
    private final LoggingAspect loggingAspect = new LoggingAspect();

    @Test
    void returnsProceedingResult() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        Object expected = new Object();
        when(joinPoint.getArgs()).thenReturn(new Object[]{"value"});
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("execute");
        when(joinPoint.getTarget()).thenReturn(this);
        when(joinPoint.proceed()).thenReturn(expected);

        assertSame(expected, loggingAspect.logAround(joinPoint));
        verify(joinPoint).proceed();
    }

    @Test
    void propagatesTargetFailure() throws Throwable {
        ProceedingJoinPoint joinPoint = mock(ProceedingJoinPoint.class);
        Signature signature = mock(Signature.class);
        IllegalStateException failure = new IllegalStateException("failed");
        when(joinPoint.getArgs()).thenReturn(new Object[0]);
        when(joinPoint.getSignature()).thenReturn(signature);
        when(signature.getName()).thenReturn("execute");
        when(joinPoint.getTarget()).thenReturn(this);
        when(joinPoint.proceed()).thenThrow(failure);

        assertSame(failure, assertThrows(IllegalStateException.class, () -> loggingAspect.logAround(joinPoint)));
    }
}
