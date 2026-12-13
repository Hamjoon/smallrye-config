package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        // Create a unique system property name to avoid collisions with existing properties
        String uniqueKey = "io.smallrye.config.test.prop." + System.nanoTime();
        String uniqueValue = "testValue";

        // Preserve any existing value for the same key
        String previousValue = System.getProperty(uniqueKey);
        try {
            // Set the test system property
            System.setProperty(uniqueKey, uniqueValue);

            // Instantiate the config source under test
            SysPropConfigSource configSource = new SysPropConfigSource();

            // Retrieve the property names from the config source
            Set<String> propertyNames = configSource.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set should not be null", propertyNames);
            assertTrue("Property names should contain the test key", propertyNames.contains(uniqueKey));
        } finally {
            // Restore the original system property state to avoid side‑effects for other tests
            if (previousValue != null) {
                System.setProperty(uniqueKey, previousValue);
            } else {
                System.clearProperty(uniqueKey);
            }
        }
    }
}
