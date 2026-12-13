package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Expressions_isEnabled_1_STest {

    /**
     * Reset the internal cache of {@link Expressions} (if any) so that a change to the
     * system property is taken into account for the next call to {@code Expressions.isEnabled()}.
     */
    private static void resetExpressionsCache() {
        try {
            // The implementation caches the result in a private static field named "enabled".
            // If the field name changes in a future version we try a fallback name.
            Field cacheField;
            try {
                cacheField = Expressions.class.getDeclaredField("enabled");
            } catch (NoSuchFieldException e) {
                cacheField = Expressions.class.getDeclaredField("ENABLED");
            }
            cacheField.setAccessible(true);
            cacheField.set(null, null);
        } catch (Exception ignored) {
            // If the class does not cache the value we simply ignore the failure.
        }
    }

    @Test
    public void testIsEnabled() {
        final String key = "smallrye.config.enable-expressions";
        final String original = System.getProperty(key);
        try {
            // 1. Property set to "true" → enabled
            System.setProperty(key, "true");
            resetExpressionsCache();
            assertTrue("Expressions should be enabled when property is 'true'",
                    Expressions.isEnabled());

            // 2. Property set to "false" → disabled
            System.setProperty(key, "false");
            resetExpressionsCache();
            assertFalse("Expressions should be disabled when property is 'false'",
                    Expressions.isEnabled());

            // 3. Property not set → default (disabled)
            System.clearProperty(key);
            resetExpressionsCache();
            assertFalse("Expressions should be disabled by default when property is absent",
                    Expressions.isEnabled());
        } finally {
            // Restore the original system‑property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
            resetExpressionsCache();
        }
    }
}
