package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class Expressions_withoutExpansion_3_STest {

    @Test
    public void testWithoutExpansion() {
        // ---- Normal value ----
        AtomicInteger callCount = new AtomicInteger();
        Supplier<String> normalSupplier = () -> {
            callCount.incrementAndGet();
            return "expected";
        };
        String result = Expressions.withoutExpansion(normalSupplier);
        assertEquals("expected", result);
        assertEquals(1, callCount.get());

        // ---- Null value ----
        Supplier<Object> nullSupplier = () -> null;
        assertNull(Expressions.withoutExpansion(nullSupplier));

        // ---- Exception propagation ----
        RuntimeException expected = new RuntimeException("boom");
        Supplier<Object> exceptionSupplier = () -> {
            throw expected;
        };
        try {
            Expressions.withoutExpansion(exceptionSupplier);
            fail("Exception should have been propagated");
        } catch (RuntimeException e) {
            assertSame(expected, e);
        }
    }
}
