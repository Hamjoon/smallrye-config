package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_SBTest {

    @Test
    public void testGetConfigSourcePosition() {
        // Build a ConfigValue with a known config source position
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("someValue")
                .withRawValue("someRawValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(42)   // the value we want to verify
                .build();

        // Verify that getConfigSourcePosition returns the value supplied to the builder
        assertEquals("Config source position should match the value set via the builder",
                42, configValue.getConfigSourcePosition());
    }
}
