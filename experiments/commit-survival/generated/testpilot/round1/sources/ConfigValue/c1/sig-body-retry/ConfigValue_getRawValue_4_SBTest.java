package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_SBTest {

    @Test
    public void testGetRawValue() {
        // Normal case: raw value is present
        ConfigValue withRaw = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();
        assertEquals("rawValue", withRaw.getRawValue());

        // Edge case: raw value is null
        ConfigValue withoutRaw = ConfigValue.builder()
                .withName("my.prop2")
                .withValue("value2")
                .withRawValue(null)          // explicitly set to null
                .withSourceName("mySource2")
                .withSourceOrdinal(200)
                .build();
        assertNull(withoutRaw.getRawValue());
    }
}
