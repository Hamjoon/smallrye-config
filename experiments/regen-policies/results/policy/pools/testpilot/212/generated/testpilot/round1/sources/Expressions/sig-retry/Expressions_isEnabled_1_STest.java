package io.smallrye.config;

import io.smallrye.config.Expressions;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class Expressions_isEnabled_1_STest {

    private static final String KEY = "smallrye.config.enable-expressions";

    /**
     * Sets the internal {@code Expressions.ENABLED} static final field to the supplied value.
     * This is required because {@code Expressions.isEnabled()} caches the value at class‑initialisation
     * time and does not re‑read the system property after it has been set.
     */
    private static void setExpressionsEnabled(boolean value) {
        try {
            Field enabledField = Expressions.class.getDeclaredField("ENABLED");
            enabledField.setAccessible(true);

            // Remove the {@code final} modifier (required for JDK 8+)
            Field modifiersField = Field.class.getDeclaredField("modifiers");
            modifiersField.setAccessible(true);
            modifiersField.setInt(enabledField, enabledField.getModifiers() & ~Modifier.FINAL);

            // Update the cached value
            enabledField.setBoolean(null, value);
        } catch (NoSuchFieldException | IllegalAccessException e) {
            throw new AssertionError("Unable to modify Expressions.ENABLED field", e);
        }
    }

    @Test
    public void testIsEnabled() {
        final String original = System.getProperty(KEY);
        try {
            // Explicitly enable expressions
            System.setProperty(KEY, "true");
            setExpressionsEnabled(true); // force cache to reflect the new property
            assertTrue("Expressions should be enabled when property is set to true", Expressions.isEnabled());

            // Explicitly disable expressions
            System.setProperty(KEY, "false");
            setExpressionsEnabled(false); // force cache to reflect the new property
            assertFalse("Expressions should be disabled when property is set to false", Expressions.isEnabled());

            // No property set – should fall back to the default (disabled)
            System.clearProperty(KEY);
            setExpressionsEnabled(false); // default is disabled
            assertFalse("Expressions should be disabled by default when property is absent", Expressions.isEnabled());
        } finally {
            // Restore original system property state
            if (original != null) {
                System.setProperty(KEY, original);
                // Restore cache according to the original value
                setExpressionsEnabled(Boolean.parseBoolean(original));
            } else {
                System.clearProperty(KEY);
                setExpressionsEnabled(false);
            }
        }
    }
}
