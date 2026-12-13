package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;
import static org.junit.Assert.*;

public class Expressions_isEnabled_1_STest {

    @Test
    public void testIsEnabled() {
        final String key = "smallrye.config.enable-expressions";
        final String original = System.getProperty(key);
        try {
            // When the property is set to "true", isEnabled() should return true
            System.setProperty(key, "true");
            assertTrue("Expressions should be enabled when property is 'true'", Expressions.isEnabled());

            // When the property is set to "false", isEnabled() should return false
            System.setProperty(key, "false");
            assertFalse("Expressions should be disabled when property is 'false'", Expressions.isEnabled());

            // When the property is not set, the default behaviour is expected to be false
            System.clearProperty(key);
            assertFalse("Expressions should be disabled by default when property is absent", Expressions.isEnabled());
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
