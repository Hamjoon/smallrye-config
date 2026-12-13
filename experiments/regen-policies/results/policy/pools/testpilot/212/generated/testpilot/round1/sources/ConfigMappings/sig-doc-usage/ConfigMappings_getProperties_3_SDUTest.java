package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigItem;
import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigClass;
import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Map;
import java.util.OptionalInt;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SDUTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        @ConfigItem(defaultValue = "default")
        String name();

        @ConfigItem
        OptionalInt port();
    }

    @Test
    public void testGetProperties() throws Exception {
        // Load the ConfigClass representation of the mapping interface
        ConfigClass configClass = ConfigMappingLoader.getConfigClass(MyConfig.class);
        assertNotNull("ConfigClass should not be null", configClass);

        // Retrieve the map of properties
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);
        assertNotNull("Properties map should not be null", properties);
        assertFalse("Properties map should not be empty", properties.isEmpty());

        // Verify that the expected keys are present
        assertTrue("Property 'my.name' should be present", properties.containsKey("my.name"));
        assertTrue("Property 'my.port' should be present", properties.containsKey("my.port"));

        // Verify details of the 'my.name' property
        Property nameProp = properties.get("my.name");
        assertEquals("default", nameProp.getDefaultValue().orElse(null));
        assertEquals(String.class, nameProp.getType());

        // Verify details of the 'my.port' property (no default value)
        Property portProp = properties.get("my.port");
        assertFalse("Port property should not have a default value", portProp.getDefaultValue().isPresent());
        assertEquals(OptionalInt.class, portProp.getType());
    }
}
