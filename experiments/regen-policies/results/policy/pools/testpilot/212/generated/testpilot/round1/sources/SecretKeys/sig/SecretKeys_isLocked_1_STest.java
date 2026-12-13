package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecretKeys_isLocked_1_STest {

    @Test
    public void testIsLocked() {
        final String PROP = "smallrye.config.secret-keys.locked";
        String original = System.getProperty(PROP);
        try {
            // No property set -> should be unlocked (false)
            System.clearProperty(PROP);
            assertFalse("Expected isLocked() to be false when property is absent", SecretKeys.isLocked());

            // Property set to "true" (case‑insensitive) -> locked
            System.setProperty(PROP, "true");
            assertTrue("Expected isLocked() to be true when property is 'true'", SecretKeys.isLocked());

            // Property set to "false" -> unlocked
            System.setProperty(PROP, "false");
            assertFalse("Expected isLocked() to be false when property is 'false'", SecretKeys.isLocked());

            // Property set to an unexpected value -> treat as unlocked (implementation‑dependent)
            System.setProperty(PROP, "unexpected");
            assertFalse("Expected isLocked() to be false for unrecognised values", SecretKeys.isLocked());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(PROP, original);
            } else {
                System.clearProperty(PROP);
            }
        }
    }
}
