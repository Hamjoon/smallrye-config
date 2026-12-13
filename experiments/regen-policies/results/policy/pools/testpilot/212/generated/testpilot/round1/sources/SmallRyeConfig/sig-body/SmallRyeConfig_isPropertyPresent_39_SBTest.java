package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_isPropertyPresent_39_SBTest {

    @Test
    public void testIsPropertyPresent() {
        // Set up system properties that will be picked up by the default config sources
        System.setProperty("test.prop", "someValue");
        System.setProperty("empty.prop", "");

        // Build a SmallRyeConfig that includes the default sources (system properties, env vars, etc.)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .build();

        try {
            // Property with a non‑empty value should be reported as present
            assertTrue("Non‑empty property should be present", config.isPropertyPresent("test.prop"));

            // Property that exists but has an empty string value should be reported as not present
            assertFalse("Empty property should not be considered present", config.isPropertyPresent("empty.prop"));

            // Completely missing property should also be reported as not present
            assertFalse("Missing property should not be considered present", config.isPropertyPresent("missing.prop"));
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("test.prop");
            System.clearProperty("empty.prop");
        }
    }
}
