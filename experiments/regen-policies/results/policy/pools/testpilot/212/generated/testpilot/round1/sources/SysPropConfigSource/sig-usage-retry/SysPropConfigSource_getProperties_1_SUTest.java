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
        // a unique key to avoid colliding with existing system properties
        final String key = "io.smallrye.config.test.prop." + System.nanoTime();
        final String value = "testValue";

        // preserve any existing value for the key and then set our test value
        final String oldValue = System.getProperty(key);
        System.setProperty(key, value);

        try {
            // instantiate the config source under test
            SysPropConfigSource configSource = new SysPropConfigSource();

            // obtain the properties map
            Map<String, String> props = configSource.getProperties();

            // the map must contain the property we just set
            assertThat("Properties map should contain the test key/value",
                    props, Matchers.hasEntry(key, value));

            // attempt to modify the returned map – it should be unmodifiable,
            // and such an attempt must not affect the underlying system properties
            try {
                props.remove(key);
                fail("Expected UnsupportedOperationException when trying to modify the returned map");
            } catch (UnsupportedOperationException expected) {
                // expected – the map is intentionally unmodifiable
            }

            // the system property must still be present with the original value
            assertEquals("System property must remain unchanged after mutating the returned map",
                    value, System.getProperty(key));

        } finally {
            // restore the original state of the system property
            if (oldValue == null) {
                System.clearProperty(key);
            } else {
                System.setProperty(key, oldValue);
            }
        }
    }
}
