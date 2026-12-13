package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_19_SBDTest {

    @Test
    public void testGetRawValue() {
        // Set up some system properties that the config will pick up via the default sources
        System.setProperty("test.raw.string", "rawValue");
        System.setProperty("test.raw.int", "123");
        System.setProperty("test.raw.ref", "${test.raw.string}");

        // Build the configuration – the default sources include system properties
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()
                .addDiscoveredSources()
                .addDiscoveredConverters()
                .build();

        try {
            // Existing property – should return the raw string value
            assertEquals("rawValue", config.getRawValue("test.raw.string"));

            // Existing property that would normally be converted to an int – still returns the raw string
            assertEquals("123", config.getRawValue("test.raw.int"));

            // Property that references another property – getRawValue returns the literal (un‑resolved) value
            assertEquals("${test.raw.string}", config.getRawValue("test.raw.ref"));

            // Non‑existent property – should return null
            assertNull(config.getRawValue("test.raw.missing"));
        } finally {
            // Clean up the system properties to avoid side effects on other tests
            System.clearProperty("test.raw.string");
            System.clearProperty("test.raw.int");
            System.clearProperty("test.raw.ref");
        }
    }
}
