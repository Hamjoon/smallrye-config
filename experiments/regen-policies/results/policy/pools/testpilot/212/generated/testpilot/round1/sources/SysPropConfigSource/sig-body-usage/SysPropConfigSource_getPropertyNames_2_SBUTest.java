package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource#getPropertyNames()}.
 */
public class SysPropConfigSource_getPropertyNames_2_SBUTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: define a unique system property for the test
        final String testKey = "io.smallrye.config.test.property";
        final String testValue = "testValue123";

        // Ensure the property is not already set
        String previous = System.getProperty(testKey);
        try {
            System.setProperty(testKey, testValue);

            // Act: create the config source and retrieve the property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> propertyNames = source.getPropertyNames();

            // Assert: the returned set contains the test property
            assertNotNull("Property names set should not be null", propertyNames);
            assertTrue("Property names should contain the test key", propertyNames.contains(testKey));

            // Additionally, verify that the set reflects the current system properties size
            // (i.e., it is not a stale copy)
            int sysPropSize = System.getProperties().stringPropertyNames().size();
            assertEquals("Returned set size should match System properties size", sysPropSize, propertyNames.size());

        } finally {
            // Cleanup: restore previous value or clear the test property
            if (previous != null) {
                System.setProperty(testKey, previous);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
