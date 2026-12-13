package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() {
        // Before calling doUnlocked the secret‑key handling must be locked
        assertFalse("SecretKeys should be locked before the call", SecretKeys.isUnlocked());

        // Supplier that checks the unlocked flag while being executed
        Supplier<String> supplier = () -> {
            assertTrue("SecretKeys must be unlocked inside the supplier", SecretKeys.isUnlocked());
            return "the‑secret‑value";
        };

        // Execute the supplier via doUnlocked
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier's result is returned unchanged
        assertEquals("the‑secret‑value", result);

        // After the call the unlocked flag must be restored to its original (locked) state
        assertFalse("SecretKeys must be locked again after doUnlocked returns", SecretKeys.isUnlocked());
    }
}
