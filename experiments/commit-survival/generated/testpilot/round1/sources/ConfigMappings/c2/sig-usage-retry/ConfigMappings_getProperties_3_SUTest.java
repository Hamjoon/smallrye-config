package io.smallrye.config;

import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SUTest {

    // Simple config mapping interface used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        String name();

        int count();
    }

    @Test
    public void testGetProperties() {
        // Build the ConfigClassWithPrefix instance for the test interface
        ConfigMappings.ConfigClassWithPrefix configClassWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, ConfigMappingInterface.Property>>> result =
                ConfigMappings.getProperties(configClassWithPrefix);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the MyConfig class as a key", result.containsKey(MyConfig.class));

        Map<String, Map<String, ConfigMappingInterface.Property>> innerMap = result.get(MyConfig.class);
        assertNotNull("Inner map for MyConfig must not be null", innerMap);
        assertFalse("Inner map for MyConfig must not be empty", innerMap.isEmpty());

        // The keys of the innermost map are the *full* property names (including the prefix).
        // For a mapping with prefix "my" we therefore expect "my.name" and "my.count".
        boolean foundName = false;
        boolean foundCount = false;

        for (Map<String, ConfigMappingInterface.Property> props : innerMap.values()) {
            if (props.containsKey("my.name")) {
                foundName = true;
            }
            if (props.containsKey("my.count")) {
                foundCount = true;
            }
        }

        assertTrue("Property 'my.name' should be present in the mapping", foundName);
        assertTrue("Property 'my.count' should be present in the mapping", foundCount);
    }
}
