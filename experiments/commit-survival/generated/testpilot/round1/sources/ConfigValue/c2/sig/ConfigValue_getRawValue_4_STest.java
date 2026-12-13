package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_STest {

    @Test
    public void testGetRawValue() {
        // ConfigValue with an explicit raw value
        ConfigValue withRaw = new ConfigValue(
                "my.prop",          // name
                "resolvedValue",    // value (after expression resolution)
                "rawValue",         // raw value (as read from the source)
                "mySource",          // source name
                100                 // source ordinal
        );
        assertEquals("rawValue", withRaw.getRawValue());

        // ConfigValue without a raw value (null raw)
        ConfigValue withoutRaw = new ConfigValue(
                "my.other.prop",
                "resolvedOther",
                null,               // raw value is null
                "otherSource",
                200
        );
        assertNull(withoutRaw.getRawValue());
    }
}
