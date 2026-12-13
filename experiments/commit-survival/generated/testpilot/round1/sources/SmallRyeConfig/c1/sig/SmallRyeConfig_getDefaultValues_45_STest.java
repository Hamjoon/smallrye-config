package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.eclipse.microprofile.config.ConfigMapping;
import org.eclipse.microprofile.config.inject.WithDefault;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getDefaultValues_45_STest {

    @ConfigMapping(prefix = "test.default")
    interface TestConfig {
        @WithDefault("hello")
        String value();
    }

    @Test
    public void testGetDefaultValues() {
        // Build a SmallRyeConfig that knows about the mapping but has no external sources providing the property
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // adds the built‑in default sources (system props, env vars, etc.)
                .addDiscoveredSources()      // adds any discovered sources – none are needed for this test
                .addMapping(TestConfig.class) // registers the mapping that contains a default value
                .build();

        // Retrieve the ConfigSource that holds the default values
        ConfigSource defaultValues = config.getDefaultValues();

        // Verify that the source is present
        assertNotNull("Default values ConfigSource should not be null", defaultValues);

        // The property name is built from the prefix and the method name
        String propertyName = "test.default.value";

        // Verify that the default value is correctly exposed by the ConfigSource
        String value = defaultValues.getValue(propertyName);
        assertNotNull("Default value for '" + propertyName + "' should be present", value);
        assertEquals("hello", value);
    }
}
