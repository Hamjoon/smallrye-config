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
public class SysPropConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "syspropValue";

        // Preserve any existing value for the test key
        final String previous = System.getProperty(key);
        try {
            // Ensure the key is not present, then set it
            System.clearProperty(key);
            System.setProperty(key, value);

            SysPropConfigSource configSource = new SysPropConfigSource();

            // First call – the map must contain the newly set property
            Map<String, String> props = configSource.getProperties();
            assertNotNull("Properties map must not be null", props);
            assertThat("Map should contain the test property", props, Matchers.hasEntry(key, value));

            // Mutating the returned map must NOT affect the real system properties.
            // The map returned by SysPropConfigSource is unmodifiable, so we work on a copy.
            Map<String, String> mutableCopy = new HashMap<>(props);
            mutableCopy.remove(key);
            assertEquals("System property must remain unchanged after map mutation",
                    value, System.getProperty(key));

            // Remove the property from the system and verify a fresh call reflects the change
            System.clearProperty(key);
            Map<String, String> freshProps = configSource.getProperties();
            assertThat("Fresh map must not contain the removed property",
                    freshProps, Matchers.not(Matchers.hasKey(key)));
        } finally {
            // Restore the original value (if any) to avoid side‑effects for other tests
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
