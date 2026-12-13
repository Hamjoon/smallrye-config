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
public class SysPropConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        final String testKey = "sysprop.test.key";
        final String testValue = "syspropTestValue";

        // Preserve any existing value for the test key
        final String originalValue = System.getProperty(testKey);
        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Create the config source and obtain the properties snapshot
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // Basic sanity checks
            assertNotNull("Properties map must not be null", props);
            assertThat("Properties must contain the test entry", props,
                    Matchers.hasEntry(testKey, testValue));

            // The returned map must be unmodifiable
            try {
                props.put("should.fail", "value");
                fail("Expected UnsupportedOperationException when modifying the returned map");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }

            // The map should be a snapshot – changes to System properties after the call must not affect it
            System.clearProperty(testKey);
            assertThat("Snapshot must still contain the original entry after System property removal",
                    props, Matchers.hasEntry(testKey, testValue));

        } finally {
            // Restore the original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
