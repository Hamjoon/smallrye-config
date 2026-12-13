package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class SysPropConfigSource_getProperties_1_SUTest {

    @Test
    public void testGetProperties() {
        final String key = "sysprop.test.key";
        final String firstValue = "firstValue";
        final String secondValue = "secondValue";

        // Preserve any existing value so we can restore it after the test
        String original = System.getProperty(key);
        try {
            // Set a known system property before creating the config source
            System.setProperty(key, firstValue);

            // Create the config source under test
            SysPropConfigSource configSource = new SysPropConfigSource();

            // Retrieve the properties map
            Map<String, String> properties = configSource.getProperties();

            // The map must contain the property we just set
            assertTrue("Properties should contain the test key", properties.containsKey(key));
            assertEquals("The value associated with the test key should match the system property",
                    firstValue, properties.get(key));

            // Change the system property after the map has been obtained
            System.setProperty(key, secondValue);

            // The previously obtained map must remain unchanged (snapshot semantics)
            assertEquals("The snapshot map must not reflect later changes to System properties",
                    firstValue, properties.get(key));
        } finally {
            // Restore the original system property state
            if (original != null) {
                System.setProperty(key, original);
            } else {
                System.clearProperty(key);
            }
        }
    }
}
