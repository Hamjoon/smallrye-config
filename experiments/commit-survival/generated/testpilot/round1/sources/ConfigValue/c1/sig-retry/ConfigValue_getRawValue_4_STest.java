package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_STest {

    @Test
    public void testGetRawValue() {
        // ConfigValue with an explicit raw value
        ConfigValue withRaw = ConfigValue.builder()
                .withName("my.prop")
                .withValue("resolved")
                .withRawValue("raw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        assertEquals("raw", withRaw.getRawValue());

        // ConfigValue without a raw value (raw should be null)
        ConfigValue withoutRaw = ConfigValue.builder()
                .withName("my.other.prop")
                .withValue("resolved")
                // no withRawValue() call
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withoutRaw.getRawValue());
    }
}
