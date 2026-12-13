package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Create a ConfigValue instance with a known raw value using the builder
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.property")          // name
                .withValue("resolvedValue")        // value (after any interpolation)
                .withRawValue("rawValue")          // rawValue (as read from the source)
                .withSourceName("mySource")        // source name
                .withSourceOrdinal(100)            // source ordinal
                .build();

        // Verify that getRawValue returns the raw value supplied to the builder
        assertEquals("rawValue", configValue.getRawValue());

        // Also verify that a ConfigValue with a null raw value behaves as expected
        ConfigValue nullRawConfigValue = ConfigValue.builder()
                .withName("another.property")
                .withValue("someValue")
                .withRawValue(null)                // rawValue is null
                .withSourceName("anotherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(nullRawConfigValue.getRawValue());
    }
}
