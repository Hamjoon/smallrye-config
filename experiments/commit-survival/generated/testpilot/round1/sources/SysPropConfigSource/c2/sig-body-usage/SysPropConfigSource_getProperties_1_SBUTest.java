package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class SysPropConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        // Create a unique system property for the test
        String key = "test.sysprop." + System.nanoTime();
        String value = "value-" + System.nanoTime();

        // Set the property
        System.setProperty(key, value);
        try {
            // Instantiate the config source
            SysPropConfigSource configSource = new SysPropConfigSource();

            // Retrieve the properties map
            Map<String, String> properties = configSource.getProperties();

            // Basic sanity checks
            assertNotNull("The properties map must not be null", properties);
            assertThat("The properties map should contain the test key", properties, Matchers.hasKey(key));
            assertEquals("The value associated with the test key must match the system property",
                    value, properties.get(key));
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
