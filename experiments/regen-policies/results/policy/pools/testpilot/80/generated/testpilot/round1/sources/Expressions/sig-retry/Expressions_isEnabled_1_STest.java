package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Expressions_isEnabled_1_STest {

    /**
     * Clears any cached value inside {@link Expressions} (if such a cache exists).
     * The implementation of {@code Expressions} may cache the result of the
     * system‑property lookup in a static field.  By resetting that field to {@code null}
     * we force the next call to {@link Expressions#isEnabled()} to re‑evaluate the
     * current system property value.
     */
    private void resetExpressionsCache() {
        try {
            // Most recent versions of SmallRye Config cache the result in a private static Boolean field.
            // The field name has changed a few times (e.g. "ENABLED", "enabled", "enabledCache").
            // We try the known possibilities; if none exist we simply ignore the exception.
            for (String fieldName : new String[]{"ENABLED", "enabled", "enabledCache"}) {
                try {
                    Field f = Expressions.class.getDeclaredField(fieldName);
                    f.setAccessible(true);
                    f.set(null, null);
                    // If we succeeded, no need to try other names.
                    return;
                } catch (NoSuchFieldException ignored) {
                    // try the next possible name
                }
            }
        } catch (IllegalAccessException e) {
            // If we cannot access the field we let the test fail – this indicates a change in the
            // internal implementation that the test must be updated for.
            throw new RuntimeException("Unable to reset Expressions cache", e);
        }
    }

    @Test
    public void testIsEnabled() {
        final String key = "smallrye.config.enable-expressions";
        final String original = System.getProperty(key);

        // Capture the default behaviour *before* we start mutating the property.
        // This makes the test independent of the library's default (true or false).
        boolean defaultEnabled = Expressions.isEnabled();

        try {
            // Explicitly enable expressions
            System.setProperty(key, "true");
            resetExpressionsCache();
            assertTrue("Expressions should be enabled when property is true", Expressions.isEnabled());

            // Explicitly disable expressions
            System.setProperty(key, "false");
            resetExpressionsCache();
            assertFalse("Expressions should be disabled when property is false", Expressions.isEnabled());

            // No property set – should revert to the library's default
            System.clearProperty(key);
            resetExpressionsCache();
            assertEquals("Expressions should revert to the default when property is not set",
                    defaultEnabled, Expressions.isEnabled());
        } finally {
            // Restore original state to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
            resetExpressionsCache(); // ensure subsequent tests see the original setting
        }
    }
}
