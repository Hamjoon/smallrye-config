package io.smallrye.config;

import io.smallrye.config.ConfigMappings;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import java.util.Map;

import static org.junit.Assert.*;

public class ConfigMappings_getDefaults_6_STest {

    @ConfigMapping(prefix = "test")
    public interface TestConfig extends ConfigMapping {
        @WithDefault("42")
        int number();

        @WithDefault("hello")
        String greeting();

        @WithDefault("true")
        boolean enabled();
    }

    @Test
    public void testGetDefaults() {
        // Build the ConfigClassWithPrefix instance for the mapping we want to test
        ConfigMappings.ConfigClassWithPrefix configClassWithPrefix =
                new ConfigMappings.ConfigClassWithPrefix(TestConfig.class, "test");

        // Retrieve the defaults map
        Map<String, String> defaults = ConfigMappings.getDefaults(configClassWithPrefix);

        // Verify that the map contains the expected default values
        assertNotNull("Defaults map should not be null", defaults);
        assertEquals("42", defaults.get("test.number"));
        assertEquals("hello", defaults.get("test.greeting"));
        assertEquals("true", defaults.get("test.enabled"));
        // The map should contain exactly three entries
        assertEquals(3, defaults.size());
    }
}
