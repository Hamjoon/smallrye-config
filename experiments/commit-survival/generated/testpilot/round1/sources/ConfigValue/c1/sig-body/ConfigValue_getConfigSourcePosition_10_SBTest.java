package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_SBTest {

    @Test
    public void testGetConfigSourcePosition() {
        // Build a ConfigValue with a known config source position
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.prop")
                .withValue("someValue")
                .withRawValue("someValue")
                .withConfigSourceName("exampleSource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(42)
                .build();

        // Verify that the getter returns the value supplied to the builder
        assertEquals("The config source position should be the one set via the builder",
                42, configValue.getConfigSourcePosition());
    }
}
