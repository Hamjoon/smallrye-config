package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.function.Supplier;

public class SecretKeys_doLocked_5_STest {

    @Test
    public void testDoLocked() {
        // Verify normal execution: supplier is invoked once and its result is returned
        AtomicInteger callCount = new AtomicInteger();
        String result = SecretKeys.doLocked(() -> {
            callCount.incrementAndGet();
            return "expected";
        });
        assertEquals("expected", result);
        assertEquals(1, callCount.get());

        // Verify that exceptions from the supplier are propagated and the supplier is still invoked
        Supplier<String> throwingSupplier = () -> {
            callCount.incrementAndGet();
            throw new IllegalStateException("boom");
        };
        try {
            SecretKeys.doLocked(throwingSupplier);
            fail("Expected IllegalStateException to be thrown");
        } catch (IllegalStateException e) {
            assertEquals("boom", e.getMessage());
            // The supplier should have been called a second time
            assertEquals(2, callCount.get());
        }
    }
}
