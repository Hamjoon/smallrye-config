package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Fixed test for {@link ConfigMappings#getProperties(ConfigMappings.ConfigClass)}.
 * The original test failed because {@code ConfigMappingLoader.getConfigClass(Class)} does not exist.
 * The correct usage is to create an instance of {@code ConfigMappingLoader} and invoke its
 * {@code getConfigClass(Class)} method.
 */
public class ConfigMappings_getProperties_3_SDTest {

    @ConfigMapping(prefix = "my")
    interface MyMapping {
        String name();
        int port();
    }

    @Test
    public void testGetProperties() {
        // Load the ConfigClass representation for the mapping interface using an instance of ConfigMappingLoader
        ConfigMappingLoader loader = new ConfigMappingLoader();
        ConfigMappings.ConfigClass configClass = loader.getConfigClass(MyMapping.class);

        // Retrieve the map of properties generated from the mapping class
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);

        // Basic sanity checks
        assertNotNull("Properties map should not be null", properties);
        assertEquals("Unexpected number of properties", 2, properties.size());

        // Verify that the expected keys (full property paths) are present
        assertTrue("Missing property for name", properties.containsKey("my.name"));
        assertTrue("Missing property for port", properties.containsKey("my.port"));

        // Verify that the Property objects themselves are non‑null
        assertNotNull("Property for name should not be null", properties.get("my.name"));
        assertNotNull("Property for port should not be null", properties.get("my.port"));
    }
}
