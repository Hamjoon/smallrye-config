package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;

/**
 * Tests for {@link SmallRyeConfigBuilder#setAddDefaultSources(boolean)}.
 */
public class SmallRyeConfigBuilder_setAddDefaultSources_59_STest {

    @Test
    public void testSetAddDefaultSources() {
        final String key = "smallrye.test.prop";
        final String value = "expectedValue";

        // Set a system property that would normally be provided by the default sources
        System.setProperty(key, value);
        try {
            // Build a config with default sources disabled
            SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                    .setAddDefaultSources(false)
                    .build();

            // The property should NOT be present
            Optional<String> missing = configWithoutDefaults.getOptionalValue(key, String.class);
            assertFalse("Property should be absent when default sources are disabled", missing.isPresent());

            // Build a config with default sources enabled (explicitly true)
            SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                    .setAddDefaultSources(true)
                    .build();

            // The property SHOULD be present and equal to the system property value
            Optional<String> present = configWithDefaults.getOptionalValue(key, String.class);
            assertTrue("Property should be present when default sources are enabled", present.isPresent());
            assertEquals("Property value should match the system property", value, present.get());
        } finally {
            // Clean up the system property to avoid side‑effects on other tests
            System.clearProperty(key);
        }
    }
}
