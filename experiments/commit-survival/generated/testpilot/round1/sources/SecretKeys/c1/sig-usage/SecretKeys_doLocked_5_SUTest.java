package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;
import java.util.concurrent.atomic.AtomicInteger;

public class SecretKeys_doLocked_5_SUTest {

    @Test
    public void testDoLocked() {
        // Verify normal execution returns the supplier's value and is called exactly once
        AtomicInteger counter = new AtomicInteger(0);
        Supplier<String> normalSupplier = () -> {
            counter.incrementAndGet();
            return "expected";
        };
        String result = SecretKeys.doLocked(normalSupplier);
        assertEquals("expected", result);
        assertEquals(1, counter.get());

        // Verify that a supplier returning null is handled correctly
        Supplier<Object> nullSupplier = () -> {
            counter.incrementAndGet();
            return null;
        };
        Object nullResult = SecretKeys.doLocked(nullSupplier);
        assertNull(nullResult);
        assertEquals(2, counter.get());

        // Verify that exceptions thrown by the supplier propagate out of doLocked
        Supplier<String> exceptionSupplier = () -> {
            counter.incrementAndGet();
            throw new IllegalStateException("boom");
        };
        try {
            SecretKeys.doLocked(exceptionSupplier);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
        }
        // Counter should have been incremented for the exception case as well
        assertEquals(3, counter.get());
    }
}
