package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.PropertiesConfigSourceProvider;
import io.smallrye.config.SmallRyeConfig;
import org.eclipse.microprofile.config.spi.ConfigSource;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Map;
import java.util.HashMap;

/**
 * Tests for {@link SmallRyeConfigBuilder#withDefaultValues(java.util.Map)}.
 */
public class SmallRyeConfigBuilder_withDefaultValues_30_STest {

    @Test
    public void testWithDefaultValues() {
        // Default values that should be present if not overridden
        Map<String, String> defaultValues = new HashMap<>();
        defaultValues.put("default.only", "defOnly");
        defaultValues.put("shared", "defShared");

        // Explicit config source that overrides one of the defaults
        Map<String, String> explicitValues = new HashMap<>();
        explicitValues.put("shared", "explicit");

        // Build the configuration
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();

        // Add the explicit source (higher priority than defaults)
        ConfigSource explicitSource = new PropertiesConfigSourceProvider(explicitValues)
                .getConfigSources(null)
                .iterator()
                .next(); // there is exactly one source in the provider
        builder.withSources(explicitSource);

        // Add the default values (lowest priority)
        builder.withDefaultValues(defaultValues);

        SmallRyeConfig config = builder.build();

        // The value that exists only in defaults should be present
        assertEquals("defOnly", config.getValue("default.only", String.class));

        // The value that is present in both defaults and explicit source
        // must come from the explicit source (higher priority)
        assertEquals("explicit", config.getValue("shared", String.class));
    }
}
