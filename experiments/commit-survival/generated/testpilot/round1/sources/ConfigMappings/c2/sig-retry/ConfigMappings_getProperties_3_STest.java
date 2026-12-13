package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_STest {

    // Simple config mapping used for the test
    @ConfigMapping(prefix = "my")
    interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // Build the key object required by the method under test
        ConfigMappings.ConfigClassWithPrefix key = new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(key);

        // Basic sanity checks on the returned structure
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the mapping class as a key", result.containsKey(MyConfig.class));

        Map<String, Map<String, Property>> byPrefix = result.get(MyConfig.class);
        assertNotNull("Prefix map must not be null", byPrefix);
        assertTrue("Prefix map must contain the supplied prefix", byPrefix.containsKey("my"));

        Map<String, Property> properties = byPrefix.get("my");
        assertNotNull("Properties map must not be null", properties);
        // The two properties defined in MyConfig must be present
        assertTrue("Properties must contain 'name'", properties.containsKey("name"));
        assertTrue("Properties must contain 'count'", properties.containsKey("count"));

        // Verify that the Property objects correspond to the expected methods
        Property nameProp = properties.get("name");
        Property countProp = properties.get("count");
        assertNotNull(nameProp);
        assertNotNull(countProp);

        // Property interface uses plain method names (no "get" prefix)
        assertEquals("Property name must match method name", "name", nameProp.name());
        assertEquals("Property name must match method name", "count", countProp.name());

        // The type information should reflect the method return types
        assertEquals("String", nameProp.type().getName());
        assertEquals("int", countProp.type().getName());
    }
}
