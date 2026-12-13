package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SUTest {

    // a minimal config mapping interface – no methods, just to have a class token
    @io.smallrye.config.ConfigMapping(prefix = "my")
    interface MyConfig {
    }

    @Test
    public void testGetProperties() {
        // Build the ConfigClassWithPrefix instance – use the public constructor (the static `of` method does not exist)
        ConfigClassWithPrefix configClassWithPrefix = new ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClassWithPrefix);

        // Basic sanity checks on the returned structure
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain an entry for MyConfig", result.containsKey(MyConfig.class));

        Map<String, Map<String, Property>> prefixMap = result.get(MyConfig.class);
        assertNotNull("Prefix map must not be null", prefixMap);
        assertTrue("Prefix map must contain the supplied prefix", prefixMap.containsKey("my"));

        Map<String, Property> properties = prefixMap.get("my");
        assertNotNull("Properties map must not be null", properties);
        // The test interface has no properties, so the map should be empty
        assertTrue("Properties map should be empty for an empty config interface", properties.isEmpty());
    }
}
