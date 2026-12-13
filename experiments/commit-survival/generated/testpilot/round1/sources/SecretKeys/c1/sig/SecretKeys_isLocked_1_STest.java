package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;
import static org.junit.Assert.*;

public class SecretKeys_isLocked_1_STest {

    @Test
    public void testIsLocked() {
        final String LOCK_PROPERTY = "smallrye.config.secret-keys.locked";
        // Preserve the original value so we don't affect other tests / the environment
        String original = System.getProperty(LOCK_PROPERTY);
        try {
            // When the property is set to "true" the method should report a locked state
            System.setProperty(LOCK_PROPERTY, "true");
            assertTrue("SecretKeys should be locked when property is 'true'", SecretKeys.isLocked());

            // When the property is set to "false" the method should report an unlocked state
            System.setProperty(LOCK_PROPERTY, "false");
            assertFalse("SecretKeys should not be locked when property is 'false'", SecretKeys.isLocked());

            // When the property is absent the default should be unlocked (false)
            System.clearProperty(LOCK_PROPERTY);
            assertFalse("SecretKeys should not be locked when property is absent", SecretKeys.isLocked());
        } finally {
            // Restore the original property value
            if (original != null) {
                System.setProperty(LOCK_PROPERTY, original);
            } else {
                System.clearProperty(LOCK_PROPERTY);
            }
        }
    }
}
