package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.source.MapConfigSource; // added import
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import org.junit.Test;
import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_withDefaultValues_33_SBTest {

    @Test
    public void testWithDefaultValues() {
        // Prepare a map with default configuration values
        Map<String, String> defaults = new HashMap<>();
        defaults.put("my.prop", "defaultValue");
        defaults.put("another.prop", "anotherDefault");

        // Create the builder and add the default values
        SmallRyeConfigBuilder builder = new SmallRyeConfigBuilder();
        SmallRyeConfigBuilder returnedBuilder = builder.withDefaultValues(defaults);

        // Verify the fluent API returns the same builder instance
        assertSame("withDefaultValues should return the same builder instance", builder, returnedBuilder);

        // Build the configuration
        SmallRyeConfig config = builder.build();

        // Verify that the default values are present in the resulting config
        assertEquals("defaultValue", config.getValue("my.prop", String.class));
        assertEquals("anotherDefault", config.getValue("another.prop", String.class));

        // Verify that a missing key returns null (or throws NoSuchElementException when using getValue)
        // Using getOptionalValue to avoid exception
        assertFalse(config.getOptionalValue("missing.prop", String.class).isPresent());

        // Verify that overriding a default value works when a higher‑ordinal source is added
        // Add a simple map‑based config source with a higher ordinal
        Map<String, String> overriding = Collections.singletonMap("my.prop", "overrideValue");
        builder.withSources(new MapConfigSource(overriding, "override-source", 500));
        SmallRyeConfig overriddenConfig = builder.build();

        // The value from the higher‑ordinal source should win
        assertEquals("overrideValue", overriddenConfig.getValue("my.prop", String.class));
    }
}
