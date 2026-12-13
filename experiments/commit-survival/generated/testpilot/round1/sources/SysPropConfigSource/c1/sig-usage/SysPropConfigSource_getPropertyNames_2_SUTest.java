package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SUTest {

    @Test
    public void testGetPropertyNames() {
        final String testKey = "sysprop.test.key";
        final String testValue = "someValue";

        // Preserve any existing value for the test key
        final String original = System.getProperty(testKey);
        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Create the config source under test
            SysPropConfigSource source = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> propertyNames = source.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set must not be null", propertyNames);
            assertThat("Property names must contain the test key", propertyNames, Matchers.hasItem(testKey));

            // Verify that the source can also read the value for the key
            assertEquals("The value returned by the source must match the system property value",
                    testValue, source.getValue(testKey));
        } finally {
            // Restore the original state to avoid side‑effects for other tests
            if (original != null) {
                System.setProperty(testKey, original);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
