package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class SmallRyeConfig_getRawValue_18_STest {

    @Test
    public void testGetRawValue() {
        // Arrange – put a known property into the system properties (the default source of SmallRyeConfig)
        final String key = "my.test.prop";
        final String value = "rawValue";
        System.setProperty(key, value);

        // Build a config that includes the default sources (system properties, env vars, etc.)
        SmallRyeConfig config = new SmallRyeConfigBuilder()
                .addDefaultSources()          // includes system properties
                .addDiscoveredSources()       // any other discovered sources – not required for the test
                .addDiscoveredConverters()    // any discovered converters – not required for the test
                .build();

        try {
            // Act – retrieve the raw value
            String raw = config.getRawValue(key);
            // Assert – the raw value should be exactly what we set
            assertEquals("The raw value should match the system property value", value, raw);

            // Act – request a non‑existent key
            String missing = config.getRawValue("non.existent.key");
            // Assert – the result must be null for unknown keys
            assertNull("A missing key should return null", missing);
        } finally {
            // Clean up the system property to avoid side effects on other tests
            System.clearProperty(key);
        }
    }
}
