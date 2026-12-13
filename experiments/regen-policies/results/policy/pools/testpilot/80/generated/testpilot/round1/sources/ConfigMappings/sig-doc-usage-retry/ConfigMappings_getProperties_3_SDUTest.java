package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMapping;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SDUTest {

    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String host();

        int port();
    }

    @Test
    public void testGetProperties() {
        // Build the holder that couples the mapping interface with its prefix
        ConfigClassWithPrefix configClass = new ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<String, Property> properties = ConfigMappings.getProperties(configClass);

        // Basic sanity checks
        assertNotNull("Returned map must not be null", properties);
        assertEquals("There should be exactly two properties", 2, properties.size());

        // Verify that the fully‑qualified keys are present
        assertTrue("Key 'my.host' must be present", properties.containsKey("my.host"));
        assertTrue("Key 'my.port' must be present", properties.containsKey("my.port"));

        // Verify a property’s meta‑data – we check the key that the Property object reports
        Property hostProp = properties.get("my.host");
        assertNotNull("Property for 'my.host' must not be null", hostProp);
        // The Property interface provides the fully‑qualified key via getKey()
        assertEquals("Property key must match the map entry", "my.host", hostProp.getKey());
    }
}
