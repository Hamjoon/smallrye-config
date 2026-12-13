package io.smallrye.config;

import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.SmallRyeConfig;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfigBuilder_setAddDefaultSources_59_SBTest {

    @Test
    public void testSetAddDefaultSources() {
        final String key = "smallrye.test.prop";
        final String value = "expected";

        // -----------------------------------------------------------------
        // 1. Verify that the default sources are added when the flag is true
        // -----------------------------------------------------------------
        System.setProperty(key, value);
        try {
            // Explicitly enable the default sources (system properties, env vars, etc.)
            SmallRyeConfig configWithDefaults = new SmallRyeConfigBuilder()
                    .setAddDefaultSources(true)   // ensure defaults are added
                    .build();

            Optional<String> present = configWithDefaults.getOptionalValue(key, String.class);
            assertTrue("Property should be present when default sources are added", present.isPresent());
            assertEquals("Property value should match the system property", value, present.get());
        } finally {
            System.clearProperty(key);
        }

        // -----------------------------------------------------------------
        // 2. Verify that the default sources are NOT added when the flag is false
        // -----------------------------------------------------------------
        System.setProperty(key, value);
        try {
            SmallRyeConfig configWithoutDefaults = new SmallRyeConfigBuilder()
                    .setAddDefaultSources(false) // the method under test
                    .build();

            Optional<String> absent = configWithoutDefaults.getOptionalValue(key, String.class);
            assertFalse("Property must NOT be present when default sources are disabled", absent.isPresent());
        } finally {
            System.clearProperty(key);
        }
    }
}
