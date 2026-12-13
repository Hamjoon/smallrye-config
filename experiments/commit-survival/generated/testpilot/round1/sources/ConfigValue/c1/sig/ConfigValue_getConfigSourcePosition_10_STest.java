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
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        // Verify that the position reported by the ConfigValue matches the one we set
        assertEquals("The config source position should be the value supplied to the builder",
                5, configValue.getConfigSourcePosition());
    }
}
