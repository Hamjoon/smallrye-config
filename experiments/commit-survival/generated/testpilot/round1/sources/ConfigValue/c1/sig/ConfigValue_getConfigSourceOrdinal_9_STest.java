package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_STest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Build a ConfigValue with a known ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.test.property")
                .withValue("someValue")
                .withRawValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(777)
                .build();

        // Verify that the getter returns the ordinal we supplied
        assertEquals("The config source ordinal should match the value set in the builder",
                777, configValue.getConfigSourceOrdinal());
    }
}
