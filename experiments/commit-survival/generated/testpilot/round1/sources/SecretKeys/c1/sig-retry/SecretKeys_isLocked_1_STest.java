package io.smallrye.config;

import io.smallrye.config.SecretKeys;
import org.junit.Test;

import java.lang.reflect.Field;
import java.lang.reflect.Modifier;

import static org.junit.Assert.*;

public class SecretKeys_isLocked_1_STest {

    private static final String LOCK_PROPERTY = "smallrye.config.secret-keys.locked";

    /**
     * Reset the internal cached lock flag of {@link SecretKeys}.
     * <p>
     * The current implementation of {@code SecretKeys} caches the value of the
     * {@code smallrye.config.secret-keys.locked} system property in a private static
     * (possibly final) field.  Because the test changes the system property at
     * runtime we need to clear that cache between checks.  This method uses
     * reflection to locate the field (it may be called {@code LOCKED} or
     * {@code locked}), makes it mutable and writes the current property value
     * into it.
     * </p>
     */
    private static void resetSecretKeysCache() {
        try {
            // try the most common name first
            Field field = SecretKeys.class.getDeclaredField("LOCKED");
            setFieldValue(field);
        } catch (NoSuchFieldException e) {
            // fallback to the lower‑case name used in older versions
            try {
                Field field = SecretKeys.class.getDeclaredField("locked");
                setFieldValue(field);
            } catch (NoSuchFieldException ex) {
                throw new IllegalStateException(
                        "Unable to locate the cached lock flag in SecretKeys", ex);
            }
        }
    }

    private static void setFieldValue(Field field) throws IllegalAccessException {
        field.setAccessible(true);

        // Remove the final modifier if it is present (required for JDK 8+)
        Field modifiers = Field.class.getDeclaredField("modifiers");
        modifiers.setAccessible(true);
        modifiers.setInt(field, field.getModifiers() & ~Modifier.FINAL);

        // Write the current system‑property value into the static field
        boolean current = Boolean.getBoolean(LOCK_PROPERTY);
        field.set(null, current);
    }

    @Test
    public void testIsLocked() {
        // Preserve the original value so we don't affect other tests / the environment
        String original = System.getProperty(LOCK_PROPERTY);
        try {
            // -----------------------------------------------------------------
            // 1) Property set to "true" → should be locked
            // -----------------------------------------------------------------
            System.setProperty(LOCK_PROPERTY, "true");
            resetSecretKeysCache(); // make SecretKeys see the new value
            assertTrue("SecretKeys should be locked when property is 'true'",
                    SecretKeys.isLocked());

            // -----------------------------------------------------------------
            // 2) Property set to "false" → should be unlocked
            // -----------------------------------------------------------------
            System.setProperty(LOCK_PROPERTY, "false");
            resetSecretKeysCache(); // refresh the cached value
            assertFalse("SecretKeys should not be locked when property is 'false'",
                    SecretKeys.isLocked());

            // -----------------------------------------------------------------
            // 3) Property cleared (absent) → default should be unlocked (false)
            // -----------------------------------------------------------------
            System.clearProperty(LOCK_PROPERTY);
            resetSecretKeysCache(); // refresh again
            assertFalse("SecretKeys should not be locked when property is absent",
                    SecretKeys.isLocked());
        } finally {
            // Restore the original property value
            if (original != null) {
                System.setProperty(LOCK_PROPERTY, original);
            } else {
                System.clearProperty(LOCK_PROPERTY);
            }
            // Ensure the cache reflects the restored state for any subsequent tests
            resetSecretKeysCache();
        }
    }
}
