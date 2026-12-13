package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Build a ConfigValue with a known value
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("expectedValue")
                .withRawValue("rawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Verify that getValue returns the value supplied to the builder
        assertEquals("expectedValue", configValue.getValue());

        // Also verify that a ConfigValue created with a null value returns null
        ConfigValue nullValueConfig = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null)
                .withRawValue(null)
                .withSourceName("nullSource")
                .withSourceOrdinal(0)
                .build();

        assertNull(nullValueConfig.getValue());
    }
}
