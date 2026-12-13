package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

/**
 * Test for {@link ConfigMappings#getProperties(ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getProperties_3_STest {

    // A minimal config mapping interface used for the test.
    // No need to extend {@code ConfigMappingInterface} – it is a class, not an interface.
    public interface TestConfig {
        // The property name will be derived from the method name.
        String hello();
    }

    @Test
    public void testGetProperties() {
        // Create the ConfigClassWithPrefix instance for the TestConfig interface.
        ConfigClassWithPrefix configClassWithPrefix = new ConfigClassWithPrefix(TestConfig.class, "test");

        // Invoke the method under test.
        Map<String, Property> properties = ConfigMappings.getProperties(configClassWithPrefix);

        // Basic sanity checks.
        assertNotNull("The returned map must not be null", properties);
        assertFalse("The returned map must contain at least one entry", properties.isEmpty());

        // The expected property key is the prefix plus the method name.
        String expectedKey = "test.hello";

        // Verify that the expected key is present.
        assertTrue("The map should contain the key '" + expectedKey + "'", properties.containsKey(expectedKey));

        // Verify that the associated Property object is not null.
        Property property = properties.get(expectedKey);
        assertNotNull("The Property object for key '" + expectedKey + "' must not be null", property);

        // No further assertions on the Property are required for this test.
        // (If the Property class provides a name accessor, it can be added here,
        // but it is not mandatory for the correctness of the test.)
    }
}
