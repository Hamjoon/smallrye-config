package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.ConfigMappingInterface;
import io.smallrye.config.ConfigMappingInterface.Property;
import io.smallrye.config.ConfigMappingInterface.LeafProperty;
import io.smallrye.config.WithDefault;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import java.util.Map;

/**
 * Tests for {@link ConfigMappings#getProperties(ConfigMappings.ConfigClassWithPrefix)}.
 */
public class ConfigMappings_getProperties_3_STest {

    // Simple configuration mapping used for the test
    @ConfigMapping(prefix = "my")
    public interface MyConfig {
        @WithDefault("default-name")
        String name();

        @WithDefault("42")
        int count();

        @WithDefault("true")
        boolean enabled();
    }

    @Test
    public void testGetProperties() {
        // Build the ConfigClassWithPrefix instance that the API expects
        ConfigMappings.ConfigClassWithPrefix configClass = new ConfigMappings.ConfigClassWithPrefix(MyConfig.class, "my");

        // Invoke the method under test
        Map<Class<?>, Map<String, Map<String, Property>>> result = ConfigMappings.getProperties(configClass);

        // Verify the outer map contains our configuration interface
        assertNotNull("Result map must not be null", result);
        assertTrue("Result must contain MyConfig class", result.containsKey(MyConfig.class));

        // Verify the second‑level map contains the expected prefix
        Map<String, Map<String, Property>> prefixMap = result.get(MyConfig.class);
        assertNotNull("Prefix map must not be null", prefixMap);
        assertTrue("Prefix map must contain the prefix 'my'", prefixMap.containsKey("my"));

        // Verify the third‑level map contains the three leaf properties we defined
        Map<String, Property> properties = prefixMap.get("my");
        assertNotNull("Properties map must not be null", properties);
        // The keys include the prefix (e.g., "my.name") as returned by ConfigMappings#getProperties
        assertThat("Properties map should contain exactly the expected keys",
                properties.keySet(),
                containsInAnyOrder("my.name", "my.count", "my.enabled"));

        // Additionally, ensure each property is a leaf property (no groups/collections in this simple case)
        for (Property prop : properties.values()) {
            assertThat("Each property should be a leaf property", prop, instanceOf(LeafProperty.class));
        }
    }
}
