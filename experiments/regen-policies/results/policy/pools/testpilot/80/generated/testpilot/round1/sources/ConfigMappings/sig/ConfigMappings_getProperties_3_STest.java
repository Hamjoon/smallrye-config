package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Test for {@link ConfigMappings#getProperties(ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getProperties_3_STest {

    // A minimal config mapping interface used for the test.
    public interface TestConfig extends ConfigMappingInterface {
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

        // Additional checks on the Property (optional, based on what Property exposes).
        // For example, ensure the property name matches the expected key.
        assertEquals("Property name should match the map key", expectedKey, property.getName());
    }
}
