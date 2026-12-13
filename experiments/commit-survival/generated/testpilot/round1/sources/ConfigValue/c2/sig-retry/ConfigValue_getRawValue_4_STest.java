package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_STest {

    @Test
    public void testGetRawValue() {
        // ConfigValue with an explicit raw value
        ConfigValue withRaw = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("resolvedValue")   // value (after expression resolution)
                .withRawValue("rawValue")     // raw value (as read from the source)
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                .build();

        assertEquals("rawValue", withRaw.getRawValue());

        // ConfigValue without a raw value (null raw)
        ConfigValue withoutRaw = ConfigValue.builder()
                .withName("my.other.prop")
                .withValue("resolvedOther")
                .withRawValue(null)           // raw value is null
                .withSourceName("otherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutRaw.getRawValue());
    }
}
