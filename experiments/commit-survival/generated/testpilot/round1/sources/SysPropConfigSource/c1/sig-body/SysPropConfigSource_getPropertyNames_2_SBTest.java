package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Set;

/**
 * Tests for {@link SysPropConfigSource#getPropertyNames()}.
 */
public class SysPropConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        final String testKey = "io.smallrye.config.test.key";
        final String testValue = "testValue";

        // Preserve any existing value for the test key
        final String originalValue = System.getProperty(testKey);
        try {
            // Set a known system property
            System.setProperty(testKey, testValue);

            // Create the config source (it reads from System.getProperties())
            SysPropConfigSource configSource = new SysPropConfigSource();

            // Retrieve the property names
            Set<String> propertyNames = configSource.getPropertyNames();

            // Basic sanity checks
            assertNotNull("Property names set should not be null", propertyNames);
            assertThat("Property names should contain the test key",
                    propertyNames, Matchers.hasItem(testKey));
        } finally {
            // Restore the original system property state
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
