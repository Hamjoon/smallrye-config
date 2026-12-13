package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueBuilder;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Create a ConfigValue with an explicit raw value that differs from the resolved value
        ConfigValue cv1 = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("resolved")        // value (after interpolation)
                .withRawValue("${my.prop}")   // rawValue (as read from the source)
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                .build();

        // The raw value should be returned unchanged
        assertEquals("${my.prop}", cv1.getRawValue());

        // Create a ConfigValue where raw value equals the resolved value
        ConfigValue cv2 = ConfigValue.builder()
                .withName("simple.prop")
                .withValue("simpleValue")
                .withRawValue("simpleValue")
                .withSourceName("defaultSource")
                .withSourceOrdinal(0)
                .build();

        // In this case getRawValue should still return the exact string supplied
        assertEquals("simpleValue", cv2.getRawValue());

        // Verify that a null raw value is handled correctly (should return null)
        ConfigValue cv3 = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null)
                .withRawValue(null)
                .withSourceName("nullSource")
                .withSourceOrdinal(0)
                .build();

        assertNull(cv3.getRawValue());
    }
}
