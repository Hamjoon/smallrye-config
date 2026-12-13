package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // non‑null value
        ConfigValue nonNull = ConfigValue.builder()
                .withName("my.prop")
                .withValue("hello")
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();
        assertEquals("hello", nonNull.getValue());

        // null value
        ConfigValue nullVal = ConfigValue.builder()
                .withName("null.prop")
                .withValue(null)
                .withConfigSourceName("source")
                .withConfigSourceOrdinal(100)
                .build();
        assertNull(nullVal.getValue());
    }
}
