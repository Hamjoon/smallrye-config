package io.smallrye.config;

import org.junit.Test;

import java.util.function.Supplier;

import static org.junit.Assert.*;

public class SecretKeys_doUnlocked_3_SUTest {

    @Test
    public void testDoUnlocked() {
        // -----------------------------------------------------------------
        // 1. Verify the initial unlocked state is false (or not unlocked)
        // -----------------------------------------------------------------
        assertFalse("SecretKeys should be locked before any call", SecretKeys.isUnlocked());

        // -----------------------------------------------------------------
        // 2. Call doUnlocked and assert that the supplier sees the unlocked flag
        // -----------------------------------------------------------------
        String result = SecretKeys.doUnlocked(new Supplier<String>() {
            @Override
            public String get() {
                // Inside the supplier the flag must be true
                assertTrue("SecretKeys must be unlocked inside doUnlocked", SecretKeys.isUnlocked());
                return "secret-value";
            }
        });

        // -----------------------------------------------------------------
        // 3. Verify the returned value is the one produced by the supplier
        // -----------------------------------------------------------------
        assertEquals("secret-value", result);

        // -----------------------------------------------------------------
        // 4. After the call the unlocked flag must be cleared again
        // -----------------------------------------------------------------
        assertFalse("SecretKeys must be locked again after doUnlocked", SecretKeys.isUnlocked());
    }
}
