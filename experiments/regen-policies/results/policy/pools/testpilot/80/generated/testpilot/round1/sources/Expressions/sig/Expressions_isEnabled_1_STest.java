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
            assertTrue("Expressions should be enabled when property is true", Expressions.isEnabled());

            // Explicitly disable expressions
            System.setProperty(key, "false");
            assertFalse("Expressions should be disabled when property is false", Expressions.isEnabled());

            // No property set – should default to disabled
            System.clearProperty(key);
            assertFalse("Expressions should be disabled when property is not set", Expressions.isEnabled());
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
