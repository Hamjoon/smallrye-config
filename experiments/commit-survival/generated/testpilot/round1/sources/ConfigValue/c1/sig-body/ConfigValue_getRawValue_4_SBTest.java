package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Normal case: raw value is present
        ConfigValue withRaw = new ConfigValue(
                "my.prop",
                "value",
                "rawValue",
                "mySource",
                100);
        assertEquals("rawValue", withRaw.getRawValue());

        // Edge case: raw value is null
        ConfigValue withoutRaw = new ConfigValue(
                "my.prop2",
                "value2",
                null,
                "mySource2",
                200);
        assertNull(withoutRaw.getRawValue());
    }
}
