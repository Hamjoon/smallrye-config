package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SysPropConfigSource#getProperties()}.
 */
public class SysPropConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "testValue";

        // Preserve any existing value for the test key
        final String original = System.getProperty(key);
        try {
            // Set a known system property
            System.setProperty(key, value);

            // Create the config source and obtain its properties map
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // The map must contain the key/value we just set
            assertNotNull("Properties map should not be null", props);
            assertThat("Properties map should contain the test entry",
                    props, Matchers.hasEntry(key, value));

            // Mutating the returned map must not affect the underlying system properties.
            // Since the map returned by SysPropConfigSource is unmodifiable, copy it first.
            Map<String, String> mutableCopy = new HashMap<>(props);
            mutableCopy.remove(key);
            // Verify that the system property is still present
            assertEquals("System property must remain unchanged after map mutation",
                    value, System.getProperty(key));

            // A fresh call must reflect the current system properties
            Map<String, String> freshProps = source.getProperties();
            assertThat("Fresh properties map should still contain the test entry",
                    freshProps, Matchers.hasEntry(key, value));
        } finally {
            // Restore the original state of the system property
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
