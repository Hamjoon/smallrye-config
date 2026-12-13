package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.WithDefault;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigMappingLoader_configMappingDefaults_5_STest {

    // Simple config‑mapping interface used only for this test.
    interface TestConfig {
        @WithDefault("defaultString")
        String myString();

        @WithDefault("123")
        int myInt();

        // No @WithDefault – should not appear in the defaults map.
        String noDefault();
    }

    @Test
    public void testConfigMappingDefaults() {
        // Act: obtain the defaults map for the test interface.
        Map<String, String> defaults = ConfigMappingLoader.configMappingDefaults(TestConfig.class);

        // Assert: the map is not null and contains exactly the two entries with the expected keys.
        assertNotNull("Defaults map must not be null", defaults);
        assertEquals("Exactly two defaults should be present", 2, defaults.size());

        // SmallRye Config converts method names to kebab‑case when building property names.
        assertEquals("defaultString", defaults.get("my-string"));
        assertEquals("123", defaults.get("my-int"));

        // The method without @WithDefault must not be present.
        assertFalse("Method without @WithDefault must not be in the map", defaults.containsKey("no-default"));
    }
}
