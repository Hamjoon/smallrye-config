package io.smallrye.config;

import io.smallrye.config.SysPropConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link SysPropConfigSource#getProperties()}.
 */
public class SysPropConfigSource_getProperties_1_SBTest {

    @Test
    public void testGetProperties() {
        // Arrange: set a unique system property that we can later verify
        final String testKey = "io.smallrye.config.testKey";
        final String testValue = "testValue123";
        System.setProperty(testKey, testValue);

        try {
            // Act: create the config source and retrieve the properties map
            SysPropConfigSource source = new SysPropConfigSource();
            Map<String, String> props = source.getProperties();

            // Assert: the map is not null and contains the property we set
            assertNotNull("The properties map should not be null", props);
            assertTrue("The properties map should contain the test key", props.containsKey(testKey));
            assertEquals("The value associated with the test key should match the system property",
                    testValue, props.get(testKey));
        } finally {
            // Clean‑up: remove the test property so it does not affect other tests
            System.clearProperty(testKey);
        }
    }
}
