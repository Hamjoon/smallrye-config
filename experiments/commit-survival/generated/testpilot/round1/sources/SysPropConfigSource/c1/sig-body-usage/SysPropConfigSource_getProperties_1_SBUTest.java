package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Map;

public class SysPropConfigSource_getProperties_1_SBUTest {

    @Test
    public void testGetProperties() {
        final String key = "test.sysprop.key";
        final String value = "testValue123";

        // Ensure a clean state before the test
        System.clearProperty(key);
        try {
            // Set a system property that the config source should expose
            System.setProperty(key, value);

            // Create the config source and retrieve its properties map
            SysPropConfigSource configSource = new SysPropConfigSource();
            Map<String, String> properties = configSource.getProperties();

            // Basic sanity checks
            assertNotNull("Properties map should not be null", properties);
            assertThat("Properties map should contain the test key/value pair",
                    properties, Matchers.hasEntry(key, value));
        } finally {
            // Clean up the system property to avoid side‑effects for other tests
            System.clearProperty(key);
        }
    }
}
