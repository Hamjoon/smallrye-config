package io.smallrye.config;

import org.junit.Test;

import java.lang.reflect.Field;

import static org.junit.Assert.*;

public class Expressions_isEnabled_1_STest {

    /**
     * SmallRye {@code Expressions} caches the configuration it reads from the
     * system properties.  Changing a system property after the class has been
     * loaded does not automatically refresh that cache, which is why the
     * original test failed.  The helper below forces the cache to be cleared
     * by resetting the private static {@code config} field (the exact name of
     * the field is the one used in the current SmallRye Config implementation).
     */
    private static void clearExpressionsCache() throws Exception {
        // The field name in the current SmallRye Config version is "config".
        // If the implementation changes, adjust the name accordingly.
        Field configField = Expressions.class.getDeclaredField("config");
        configField.setAccessible(true);
        configField.set(null, null); // clear the cached Config instance
    }

    @Test
    public void testIsEnabled() throws Exception {
        final String key = "smallrye.config.enable-expressions";
        final String original = System.getProperty(key);

        try {
            // -----------------------------------------------------------------
            // 1) Explicitly disable expressions
            // -----------------------------------------------------------------
            System.setProperty(key, "false");
            clearExpressionsCache();               // force re‑evaluation of the property
            assertFalse(
                "Expressions should be disabled when property is set to false",
                Expressions.isEnabled()
            );

            // -----------------------------------------------------------------
            // 2) Explicitly enable expressions
            // -----------------------------------------------------------------
            System.setProperty(key, "true");
            clearExpressionsCache();               // force re‑evaluation again
            assertTrue(
                "Expressions should be enabled when property is set to true",
                Expressions.isEnabled()
            );
        } finally {
            // -----------------------------------------------------------------
            // Restore the original system‑property state and clear the cache so
            // that other tests are not affected.
            // -----------------------------------------------------------------
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
            clearExpressionsCache();
        }
    }
}
