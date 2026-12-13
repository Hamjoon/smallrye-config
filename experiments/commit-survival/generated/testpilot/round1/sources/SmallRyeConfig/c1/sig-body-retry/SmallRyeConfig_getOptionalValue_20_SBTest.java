package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import org.junit.Test;

import java.util.Optional;

import static org.junit.Assert.*;

public class SmallRyeConfig_getOptionalValue_20_SBTest {

    @Test
    public void testGetOptionalValue() {
        // Set up system properties that the config will read
        System.setProperty("test.int", "42");
        System.setProperty("test.bool", "true");
        try {
            // Build a SmallRyeConfig that includes system properties
            SmallRyeConfig config = new SmallRyeConfigBuilder()
                    .addDefaultSources()          // includes system properties
                    .addDiscoveredSources()
                    .addDiscoveredConverters()
                    .build();

            // 1. Existing key – Integer conversion (uses built‑in converter)
            Optional<Integer> intOpt = config.getOptionalValue("test.int", Integer.class);
            assertTrue("Optional should be present for existing key", intOpt.isPresent());
            assertEquals(Integer.valueOf(42), intOpt.get());

            // 2. Existing key – Boolean conversion (uses built‑in converter)
            Optional<Boolean> boolOpt = config.getOptionalValue("test.bool", Boolean.class);
            assertTrue("Optional should be present for existing boolean key", boolOpt.isPresent());
            assertEquals(Boolean.TRUE, boolOpt.get());

            // 3. Missing key – should return empty Optional
            Optional<String> missingOpt = config.getOptionalValue("non.existent.key", String.class);
            assertFalse("Optional should be empty for missing key", missingOpt.isPresent());
        } finally {
            // Clean up the system properties to avoid side‑effects on other tests
            System.clearProperty("test.int");
            System.clearProperty("test.bool");
        }
    }
}
