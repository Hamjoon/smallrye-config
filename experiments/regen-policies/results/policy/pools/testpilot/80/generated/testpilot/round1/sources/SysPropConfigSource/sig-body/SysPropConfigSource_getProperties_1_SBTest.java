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
public class SysPropConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "testValue123";

        // Preserve any existing value and set the test property
        final String previous = System.setProperty(key, value);
        try {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            assertNotNull("Returned properties map must not be null", props);
            // Verify that the map contains the property we just set
            assertThat("Properties map should contain the test key/value pair",
                    props, Matchers.hasEntry(key, value));
        } finally {
            // Restore the original system property state
            if (previous != null) {
                System.setProperty(key, previous);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
