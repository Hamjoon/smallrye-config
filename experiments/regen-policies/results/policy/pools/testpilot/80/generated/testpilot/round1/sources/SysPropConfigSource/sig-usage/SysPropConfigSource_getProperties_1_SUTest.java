package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Map;

/**
 * Tests for {@link SysPropConfigSource#getProperties()}.
 */
public class SysPropConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "sysprop-test-value";

        // Preserve any existing value for the key so we can restore it later
        final String original = System.getProperty(key);
        try {
            // Set a known system property before creating the config source
            System.setProperty(key, value);

            // Create the config source under test
            SysPropConfigSource configSource = new SysPropConfigSource();

            // Retrieve the properties map
            Map<String, String> props = configSource.getProperties();

            // The map must contain the property we just set
            assertThat("Properties should contain the test key/value pair",
                    props, Matchers.hasEntry(key, value));

            // The returned map must be unmodifiable – attempting to modify it should throw
            try {
                props.put("some.other.key", "someOtherValue");
                fail("Expected UnsupportedOperationException when modifying the properties map");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }

            // Verify that the config source reports the correct name (optional sanity check)
            assertNotNull("Config source name should not be null", configSource.getName());

        } finally {
            // Clean up: restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
