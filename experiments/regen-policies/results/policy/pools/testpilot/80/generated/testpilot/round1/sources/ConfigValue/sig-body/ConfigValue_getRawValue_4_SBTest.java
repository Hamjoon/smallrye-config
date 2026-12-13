package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Create a ConfigValue instance with a known raw value
        ConfigValue configValue = new ConfigValue(
                "my.property",          // name
                "resolvedValue",        // value (after any interpolation)
                "rawValue",             // rawValue (as read from the source)
                "mySource",             // source name
                100                     // source ordinal
        );

        // Verify that getRawValue returns the raw value supplied to the constructor
        assertEquals("rawValue", configValue.getRawValue());

        // Also verify that a ConfigValue with a null raw value behaves as expected
        ConfigValue nullRawConfigValue = new ConfigValue(
                "another.property",
                "someValue",
                null,                   // rawValue is null
                "anotherSource",
                200
        );

        assertNull(nullRawConfigValue.getRawValue());
    }
}
