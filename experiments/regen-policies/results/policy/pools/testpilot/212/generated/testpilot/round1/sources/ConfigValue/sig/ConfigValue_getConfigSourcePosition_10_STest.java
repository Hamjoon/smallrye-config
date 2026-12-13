package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourcePosition_10_STest {

    @Test
    public void testGetConfigSourcePosition() {
        // Build a ConfigValue with a known source position
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withConfigSourcePosition(42)
                .build();

        // Verify that the position reported by the getter matches the value set in the builder
        assertEquals("The config source position should be the one provided to the builder",
                42, configValue.getConfigSourcePosition());
    }
}
