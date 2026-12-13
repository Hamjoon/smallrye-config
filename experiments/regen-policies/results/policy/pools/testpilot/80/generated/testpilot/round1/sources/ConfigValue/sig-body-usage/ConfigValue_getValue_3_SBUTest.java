package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Test with a non‑null value
        ConfigValue nonNull = ConfigValue.builder()
                .withName("my.prop")
                .withValue("hello")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();
        assertEquals("hello", nonNull.getValue());

        // Test with a null value
        ConfigValue nullValue = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();
        assertNull(nullValue.getValue());
    }
}
