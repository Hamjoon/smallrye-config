package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Set;

public class SysPropConfigSource_getPropertyNames_2_SBTest {

    @Test
    public void testGetPropertyNames() {
        // Arrange: define a unique system property for the test
        final String testKey = "io.smallrye.config.testProp";
        final String testValue = "testValue";

        // Preserve any existing value so we can restore it later
        String originalValue = System.getProperty(testKey);
        try {
            System.setProperty(testKey, testValue);

            // Act: create the config source and retrieve property names
            SysPropConfigSource source = new SysPropConfigSource();
            Set<String> propertyNames = source.getPropertyNames();

            // Assert: the returned set should contain our test property
            assertNotNull("Property names set should not be null", propertyNames);
            assertTrue("Property names should contain the test key", propertyNames.contains(testKey));

            // Additionally, verify that the set is a live view of System properties
            // (modifying System properties after retrieval should be reflected)
            final String anotherKey = "io.smallrye.config.anotherTestProp";
            System.setProperty(anotherKey, "anotherValue");
            assertTrue("Property names should reflect newly added system property",
                    propertyNames.contains(anotherKey));
        } finally {
            // Cleanup: restore original value or clear the test property
            if (originalValue != null) {
                System.setProperty(testKey, originalValue);
            } else {
                System.clearProperty(testKey);
            }
            System.clearProperty("io.smallrye.config.anotherTestProp");
        }
    }
}
