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
            // Explicitly enable expressions
            System.setProperty(key, "true");
            assertTrue("Expressions should be enabled when property is set to true", Expressions.isEnabled());

            // Explicitly disable expressions
            System.setProperty(key, "false");
            assertFalse("Expressions should be disabled when property is set to false", Expressions.isEnabled());

            // No property set – should fall back to the default (disabled)
            System.clearProperty(key);
            assertFalse("Expressions should be disabled by default when property is absent", Expressions.isEnabled());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
