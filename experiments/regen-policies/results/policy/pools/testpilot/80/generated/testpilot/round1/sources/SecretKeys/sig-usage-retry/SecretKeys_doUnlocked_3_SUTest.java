package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

import java.util.concurrent.atomic.AtomicBoolean;
import java.util.function.Supplier;

/**
 * Tests the {@link SecretKeys#doUnlocked(java.util.function.Supplier)} method.
 *
 * The original test tried to read the internal {@code UNLOCKED} flag via reflection,
 * but the field name is not part of the public API and may change between versions.
 * SmallRye Config provides a public {@code SecretKeys.isUnlocked()} method that
 * returns the current state of the flag, so the test can rely on that instead of
 * using reflection.
 */
public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() {
        // Verify that the unlocked flag is false before the call
        assertFalse(isUnlocked());

        AtomicBoolean supplierInvoked = new AtomicBoolean(false);

        Supplier<String> supplier = () -> {
            // Inside the supplier the flag must be true
            assertTrue(isUnlocked());
            supplierInvoked.set(true);
            return "secretValue";
        };

        // Execute the method under test
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier was executed and the correct value is returned
        assertTrue(supplierInvoked.get());
        assertEquals("secretValue", result);

        // After execution the unlocked flag must be cleared again
        assertFalse(isUnlocked());
    }

    /**
     * Helper that delegates to the public {@link SecretKeys#isUnlocked()} method.
     * This avoids fragile reflection on internal fields.
     */
    private static boolean isUnlocked() {
        return SecretKeys.isUnlocked();
    }
}
