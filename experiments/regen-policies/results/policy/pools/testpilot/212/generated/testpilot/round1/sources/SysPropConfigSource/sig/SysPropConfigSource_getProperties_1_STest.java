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
public class SysPropConfigSource_getProperties_1_STest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String value = "syspropTestValue";

        // Preserve any existing value and set the test property
        final String previous = System.setProperty(key, value);
        try {
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // The map must not be null and must contain the property we set
            assertNotNull("Properties map should not be null", props);
            assertThat("Properties map should contain the test entry",
                    props, Matchers.hasEntry(key, value));

            // The returned map should be unmodifiable
            try {
                props.put("another.key", "anotherValue");
                fail("Properties map should be unmodifiable");
            } catch (UnsupportedOperationException expected) {
                // expected behaviour
            }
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
