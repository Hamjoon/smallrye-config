package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Create a unique system property name to avoid collisions with existing properties
        String uniqueKey = "test.sysprop." + System.nanoTime();
        String uniqueValue = "someValue";

        // Preserve any existing value for the same key
        String previousValue = System.getProperty(uniqueKey);
        System.setProperty(uniqueKey, uniqueValue);

        try {
            // Instantiate the config source and retrieve the property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> propertyNames = source.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set should not be null", propertyNames);
            assertTrue("Property names should contain the newly set key", propertyNames.contains(uniqueKey));
        } finally {
            // Restore the original state of the system property
            if (previousValue != null) {
                System.setProperty(uniqueKey, previousValue);
            } else {
                System.clearProperty(uniqueKey);
            }
        }
    }
}
