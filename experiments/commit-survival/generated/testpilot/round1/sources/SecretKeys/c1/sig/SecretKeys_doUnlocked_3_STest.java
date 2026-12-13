package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.function.Supplier;

/**
 * Tests for {@link SecretKeys#doUnlocked(java.util.function.Supplier)}.
 */
public class SecretKeys_doUnlocked_3_STest {

    @Test
    public void testDoUnlocked() {
        // Ensure the unlocked flag is in its default (locked) state before the test.
        // The default implementation of SecretKeys starts locked, so we just assert it.
        assertFalse("SecretKeys should be locked before doUnlocked", SecretKeys.isUnlocked());

        final String expected = "unlockedResult";

        // Call doUnlocked with a supplier that checks the unlocked state.
        String actual = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the SecretKeys must be unlocked.
                assertTrue("SecretKeys should be unlocked inside the supplier", SecretKeys.isUnlocked());
                return expected;
            }
        });

        // Verify the supplier's result is returned unchanged.
        assertEquals("doUnlocked should return the supplier's value", expected, actual);

        // After the call the unlocked flag must be restored to its original (locked) state.
        assertFalse("SecretKeys should be locked again after doUnlocked", SecretKeys.isUnlocked());
    }
}
