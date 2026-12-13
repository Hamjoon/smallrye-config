package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;

/**
 * Tests for {@link ConfigMappingLoader#configMappingProperties(Class)}.
 */
public class ConfigMappingLoader_configMappingProperties_4_STest {

    // Simple config‑mapping interface used only for this test
    @ConfigMapping(prefix = "my")
    public static interface MyConfig {
        @WithDefault("42")
        int number();

        // No default – the loader should still expose the property name
        String name();
    }

    @Test
    public void testConfigMappingProperties() {
        // Act: obtain the mapping of property names to their default values
        Map<String, String> props = ConfigMappingLoader.configMappingProperties(MyConfig.class);

        // Assert: the map is not null and contains the expected entries
        assertNotNull("The returned map must not be null", props);
        assertTrue("The map must contain the 'my.number' property", props.containsKey("my.number"));
        assertEquals("The default value for 'my.number' must be '42'", "42", props.get("my.number"));

        // The property without a @WithDefault should still be present with a null value
        assertTrue("The map must contain the 'my.name' property", props.containsKey("my.name"));
        assertNull("The default value for 'my.name' must be null", props.get("my.name"));
    }
}
