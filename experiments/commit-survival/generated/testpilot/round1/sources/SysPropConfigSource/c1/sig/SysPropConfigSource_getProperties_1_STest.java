package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SysPropConfigSource#getProperties()}.
 */
public class SysPropConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        final String testKey = "sysprop.test.key";
        final String testValue = "syspropTestValue";

        // Preserve any existing value for the test key
        String original = System.getProperty(testKey);
        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Create the config source and obtain the properties map
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // Basic sanity checks
            assertNotNull("Properties map must not be null", props);
            assertTrue("Properties map must contain the test key", props.containsKey(testKey));
            assertEquals("Value for the test key must match the system property", testValue, props.get(testKey));

            // The returned map should be unmodifiable – attempting to modify it must throw
            try {
                props.put("some.other.key", "value");
                fail("Expected UnsupportedOperationException when modifying the returned properties map");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(testKey, original);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
