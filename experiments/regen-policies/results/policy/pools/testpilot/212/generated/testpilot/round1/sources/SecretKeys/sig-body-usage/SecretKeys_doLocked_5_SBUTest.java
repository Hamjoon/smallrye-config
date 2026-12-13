package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

public class SecretKeys_doLocked_5_SBUTest {

    @Test
    public void testDoLocked() {
        // Ensure we start unlocked
        assertFalse("Lock should be false before test", SecretKeys.isLocked());

        // This flag will be set inside the inner doLocked call
        AtomicBoolean innerSeenLocked = new AtomicBoolean(false);

        // Outer supplier – will be executed by doLocked
        Supplier<String> outerSupplier = () -> {
            // At this point the lock must be true (set by the outer doLocked)
            assertTrue("Lock must be true inside outer supplier", SecretKeys.isLocked());

            // Call the inner doLocked – it should see the lock already true
            return SecretKeys.doLocked(() -> {
                // Record the lock state seen by the inner supplier
                innerSeenLocked.set(SecretKeys.isLocked());
                return "inner-result";
            });
        };

        // Execute the outer doLocked
        String result = SecretKeys.doLocked(outerSupplier);

        // Verify the result propagated correctly
        assertEquals("inner-result", result);

        // After the outer call finishes the lock must be cleared
        assertFalse("Lock must be false after doLocked returns", SecretKeys.isLocked());

        // The inner supplier must have observed the lock as true
        assertTrue("Inner supplier should have seen the lock as true", innerSeenLocked.get());
    }
}
