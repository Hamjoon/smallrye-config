package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import java.util.function.Supplier;
import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() {
        // Pre‑condition: the unlocked flag must be false before the call
        assertFalse("SecretKeys should start locked", SecretKeys.isUnlocked());

        // Supplier that asserts the unlocked flag is true while being executed
        Supplier<String> supplier = () -> {
            assertTrue("SecretKeys must be unlocked inside the supplier", SecretKeys.isUnlocked());
            return "secretValue";
        };

        // Execute the method under test
        String result = SecretKeys.doUnlocked(supplier);

        // Verify the supplier's result is returned unchanged
        assertEquals("secretValue", result);

        // Post‑condition: the unlocked flag must be restored to false after execution
        assertFalse("SecretKeys must be locked again after doUnlocked", SecretKeys.isUnlocked());
    }
}
