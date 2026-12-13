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
        // Arrange: define a unique system property for the test
        final String testKey = "io.smallrye.config.testKey";
        final String testValue = "testValue";

        // Preserve any existing value so we can restore it after the test
        final String previousValue = System.getProperty(testKey);
        try {
            System.setProperty(testKey, testValue);

            // Act: create the config source and retrieve the property names
            SysPropConfigSource configSource = new SysPropConfigSource();
            Set<String> propertyNames = configSource.getPropertyNames();

            // Assert: the returned set contains our test key
            assertNotNull("Property names set should not be null", propertyNames);
            assertThat("Property names should contain the test key", propertyNames, Matchers.hasItem(testKey));

            // Additionally, verify that the set reflects the underlying system properties size
            int expectedSize = System.getProperties().keySet().size();
            assertEquals("Property names set size should match system properties size", expectedSize, propertyNames.size());

        } finally {
            // Cleanup: restore the original value (or clear if it was not set)
            if (previousValue != null) {
                System.setProperty(testKey, previousValue);
            } else {
                System.clearProperty(testKey);
            }
        }
    }
}
