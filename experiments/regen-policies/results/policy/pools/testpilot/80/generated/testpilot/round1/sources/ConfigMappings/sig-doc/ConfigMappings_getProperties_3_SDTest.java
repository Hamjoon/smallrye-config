package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;
import java.util.Map;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigMappings_getProperties_3_SDTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();
    }

    @Test
    public void testGetProperties() {
        // Build the ConfigClassWithPrefix instance for the mapping interface
        ConfigClassWithPrefix configClass = ConfigClassWithPrefix.of(MyConfig.class, "my");

        // Invoke the method under test
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);

        // Verify that the map contains the expected entry
        assertNotNull("Returned map must not be null", properties);
        assertThat("Map should contain the property key 'my.name'", properties.keySet(),
                hasItem("my.name"));

        Property nameProp = properties.get("my.name");
        assertNotNull("Property for key 'my.name' must not be null", nameProp);
        // The property name inside the Property object should be the method name
        assertEquals("Property name should match the method name", "name", nameProp.getName());
    }
}
