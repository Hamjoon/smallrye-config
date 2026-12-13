package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.security.Permission;

/**
 * Tests for {@link SysPropConfigSource#getProperties()}.
 */
public class SysPropConfigSource_getProperties_1_SBTest {

    /**
     * Verifies that {@code getProperties()} returns an unmodifiable map containing the current
     * system properties and works both with and without a {@link SecurityManager} installed.
     */
    @Test
    public void testGetProperties() {
        // Preserve the original security manager so we can restore it after the test.
        SecurityManager originalSm = System.getSecurityManager();

        // A unique property that we can safely add and later remove.
        final String testKey = "io.smallrye.config.testKey";
        final String testValue = "testValue";

        try {
            // -----------------------------------------------------------------
            // 1. No SecurityManager (the common case)
            // -----------------------------------------------------------------
            System.setSecurityManager(null);
            System.setProperty(testKey, testValue);

            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            assertNotNull("Properties map must not be null", props);
            assertEquals("Map must contain the test property", testValue, props.get(testKey));

            // The map must be unmodifiable – any mutating operation should throw.
            try {
                props.put("shouldFail", "value");
                fail("Expected UnsupportedOperationException when modifying the returned map");
            } catch (UnsupportedOperationException expected) {
                // expected
            }

            // -----------------------------------------------------------------
            // 2. With a permissive SecurityManager (the privileged branch)
            // -----------------------------------------------------------------
            System.setSecurityManager(new AllowAllSecurityManager());

            SysPropConfigSource sourceSec = new SysPropConfigSource();
            Map<String, String> propsSec = sourceSec.getProperties();

            assertNotNull("Properties map must not be null when a SecurityManager is present", propsSec);
            assertEquals("Map must still contain the test property under SecurityManager",
                    testValue, propsSec.get(testKey));

            // Again verify immutability.
            try {
                propsSec.remove(testKey);
                fail("Expected UnsupportedOperationException when modifying the returned map under SecurityManager");
            } catch (UnsupportedOperationException expected) {
                // expected
            }

        } finally {
            // Clean up: remove the test property and restore the original SecurityManager.
            System.clearProperty(testKey);
            System.setSecurityManager(originalSm);
        }
    }

    /**
     * A very permissive {@link SecurityManager} that allows all operations.
     * Used to force the privileged branch of {@code SysPropConfigSource#getProperties()}.
     */
    private static final class AllowAllSecurityManager extends SecurityManager {
        @Override
        public void checkPermission(Permission perm) {
            // allow everything
        }

        @Override
        public void checkPermission(Permission perm, Object context) {
            // allow everything
        }
    }
}
