package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // ----- non‑null value -------------------------------------------------
        String expected = "testValue";
        ConfigValue nonNull = ConfigValue.builder()
                .withName("my.prop")
                .withValue(expected)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        assertEquals("ConfigValue#getValue() should return the value supplied to the builder",
                expected, nonNull.getValue());

        // ----- null value -----------------------------------------------------
        ConfigValue nullValue = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null)
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        assertNull("ConfigValue#getValue() should return null when the value is null",
                nullValue.getValue());
    }
}
