package io.smallrye.config;

import io.smallrye.config.ConfigMappingLoader;
import io.smallrye.config.ConfigMapping;
import io.smallrye.config.WithDefault;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigMappingLoader_getConfigMapping_2_STest {

    @ConfigMapping(prefix = "test")
    public interface TestConfig {
        @WithDefault("hello")
        String greeting();
    }

    @Test
    public void testGetConfigMapping() {
        // Set a system property that should be picked up by the config mapping
        System.setProperty("test.greeting", "world");
        try {
            // Load the mapping – the property value should override the default
            TestConfig config = ConfigMappingLoader.getConfigMapping(TestConfig.class);
            assertNotNull("Config mapping should not be null", config);
            assertEquals("world", config.greeting());

            // Remove the property to verify that the default value is used
            System.clearProperty("test.greeting");
            TestConfig configWithDefault = ConfigMappingLoader.getConfigMapping(TestConfig.class);
            assertNotNull("Config mapping with default should not be null", configWithDefault);
            assertEquals("hello", configWithDefault.greeting());
        } finally {
            // Ensure the system property does not leak into other tests
            System.clearProperty("test.greeting");
        }
    }
}
