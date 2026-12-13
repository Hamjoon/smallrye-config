package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getRawValue_4_STest {

    @Test
    public void testGetRawValue() {
        // ConfigValue with an explicit raw value
        ConfigValue withRaw = ConfigValue.builder()
                .withName("my.prop")
                .withValue("resolved")
                .withRawValue("${my.prop}")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        assertEquals("Raw value should be the one supplied to the builder",
                "${my.prop}", withRaw.getRawValue());

        // ConfigValue without a raw value (raw value defaults to null)
        ConfigValue withoutRaw = ConfigValue.builder()
                .withName("another.prop")
                .withValue("plain")
                .withSourceName("anotherSource")
                .withSourceOrdinal(200)
                .build();

        assertNull("Raw value should be null when not set in the builder", withoutRaw.getRawValue());
    }
}
