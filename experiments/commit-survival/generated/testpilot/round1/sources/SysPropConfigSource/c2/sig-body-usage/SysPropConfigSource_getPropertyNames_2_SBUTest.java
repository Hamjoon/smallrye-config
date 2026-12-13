package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Create a unique system property to avoid clashes with existing properties
        String key = "test.sysprop." + System.nanoTime();
        String value = "someValue";

        // Preserve any existing value for the same key
        String previous = System.setProperty(key, value);
        try {
            // Instantiate the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names from the source
            Set<String> propertyNames = source.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set should not be null", propertyNames);
            assertTrue("Property names should contain the test key", propertyNames.contains(key));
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
