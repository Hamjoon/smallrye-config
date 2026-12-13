package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Create a ConfigValue with an explicit raw value that differs from the resolved value
        ConfigValue cv1 = new ConfigValue(
                "my.prop",          // name
                "resolved",         // value (after interpolation)
                "${my.prop}",       // rawValue (as read from the source)
                "mySource",         // source name
                100                 // source ordinal
        );

        // The raw value should be returned unchanged
        assertEquals("${my.prop}", cv1.getRawValue());

        // Create a ConfigValue where raw value equals the resolved value
        ConfigValue cv2 = new ConfigValue(
                "simple.prop",
                "simpleValue",
                "simpleValue",
                "defaultSource",
                0
        );

        // In this case getRawValue should still return the exact string supplied
        assertEquals("simpleValue", cv2.getRawValue());

        // Verify that a null raw value is handled correctly (should return null)
        ConfigValue cv3 = new ConfigValue(
                "null.prop",
                null,
                null,
                "nullSource",
                0
        );

        assertNull(cv3.getRawValue());
    }
}
