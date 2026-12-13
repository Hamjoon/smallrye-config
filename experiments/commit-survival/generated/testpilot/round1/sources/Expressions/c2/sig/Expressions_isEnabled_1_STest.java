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
            // Explicitly disable expressions
            System.setProperty(key, "false");
            assertFalse("Expressions should be disabled when property is set to false", Expressions.isEnabled());

            // Explicitly enable expressions
            System.setProperty(key, "true");
            assertTrue("Expressions should be enabled when property is set to true", Expressions.isEnabled());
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
