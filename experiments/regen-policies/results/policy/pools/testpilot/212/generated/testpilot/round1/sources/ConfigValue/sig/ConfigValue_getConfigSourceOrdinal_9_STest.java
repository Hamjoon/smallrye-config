package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceOrdinal_9_STest {

    @Test
    public void testGetConfigSourceOrdinal() {
        // Build a ConfigValue with an explicit config source ordinal
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceOrdinal(456)
                .build();

        // Verify that the getter returns the ordinal we set
        assertEquals("The config source ordinal should match the value supplied to the builder",
                456, configValue.getConfigSourceOrdinal());

        // Also verify the default when no ordinal is supplied (should be 0)
        ConfigValue defaultOrdinalValue = ConfigValue.builder()
                .withName("other.prop")
                .withValue("otherValue")
                .build();

        assertEquals("When no ordinal is supplied the default should be 0",
                0, defaultOrdinalValue.getConfigSourceOrdinal());
    }
}
