package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBUTest {

    @Test
    public void testGetName() {
        // Build a ConfigValue with a known name
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.property")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // Verify that getName() returns the name supplied to the builder
        assertEquals("my.property", configValue.getName());
    }
}
