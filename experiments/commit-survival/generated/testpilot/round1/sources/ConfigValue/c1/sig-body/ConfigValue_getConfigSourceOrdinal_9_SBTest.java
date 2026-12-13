package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_SBTest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Build a ConfigValue with a known source ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .build();

        // Verify that the getter returns the ordinal we supplied
        assertEquals("The config source ordinal should be the one set via the builder",
                123, configValue.getConfigSourceOrdinal());
    }
}
