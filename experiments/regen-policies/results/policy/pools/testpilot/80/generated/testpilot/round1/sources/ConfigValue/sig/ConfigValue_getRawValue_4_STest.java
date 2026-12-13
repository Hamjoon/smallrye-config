package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_STest {

    @Test
    public void testGetRawValue() {
        // ConfigValue with an explicit raw value
        ConfigValue withRaw = ConfigValue.builder()
                .withName("test.prop")
                .withValue("converted")
                .withRawValue("rawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .build();

        assertEquals("rawValue", withRaw.getRawValue());

        // ConfigValue without a raw value (should be null)
        ConfigValue withoutRaw = ConfigValue.builder()
                .withName("another.prop")
                .withValue("convertedAgain")
                .withSourceName("otherSource")
                .withSourceOrdinal(300)
                .build();

        assertNull(withoutRaw.getRawValue());
    }
}
