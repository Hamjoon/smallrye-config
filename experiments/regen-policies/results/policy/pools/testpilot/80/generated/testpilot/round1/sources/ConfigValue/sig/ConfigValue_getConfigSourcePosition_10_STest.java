package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_STest {

    @Test
    public void testGetConfigSourcePosition() {
        // Build a ConfigValue with a known source position
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("someValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(42)   // the position we want to verify
                .build();

        // Verify that getConfigSourcePosition returns the value supplied to the builder
        assertEquals("The config source position should be the one set via the builder",
                42, configValue.getConfigSourcePosition());
    }
}
