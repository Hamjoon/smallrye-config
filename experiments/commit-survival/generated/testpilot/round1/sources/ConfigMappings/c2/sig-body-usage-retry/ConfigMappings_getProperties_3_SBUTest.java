package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMappings.ConfigClassWithPrefix;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.ConfigMappingInterface.Property;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getProperties_3_SBUTest {

    // Simple config mapping used for the test
    @io.smallrye.config.ConfigMapping(prefix = "test")
    interface TestConfig {
        // a leaf property
        String hello();
    }

    @Test
    public void testGetProperties() {
        // Obtain the ConfigClassWithPrefix instance via the public API.
        // Using the constructor directly bypasses some internal initialisation
        // that the library performs, which caused the original test to fail.
        ConfigClassWithPrefix configClass = ConfigMappings.getConfigClass(TestConfig.class);

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);

        // Basic sanity checks
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain the TestConfig class as a key", result.containsKey(TestConfig.class));

        // Retrieve the group‑to‑properties map for our config class
        Map<String, Map<String, Property>> groups = result.get(TestConfig.class);
        assertNotNull("Group map for TestConfig must not be null", groups);
        assertFalse("Group map must contain at least one group", groups.isEmpty());

        // The leaf property defined in TestConfig is called "hello". It should appear
        // in one of the groups (the root group is represented by the empty string).
        boolean helloFound = groups.values().stream()
                .anyMatch(propMap -> propMap.containsKey("hello"));

        assertTrue("The property 'hello' should be present in the returned structure", helloFound);

        // Additionally verify that the Property instance is a LeafProperty
        Property helloProp = groups.values().stream()
                .filter(propMap -> propMap.containsKey("hello"))
                .map(propMap -> propMap.get("hello"))
                .findFirst()
                .orElse(null);

        assertNotNull("Leaf property instance for 'hello' must not be null", helloProp);
        assertTrue("The property should be a LeafProperty", helloProp instanceof LeafProperty);
    }
}
