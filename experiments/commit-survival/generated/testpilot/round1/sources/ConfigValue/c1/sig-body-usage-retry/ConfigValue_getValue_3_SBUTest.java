package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBUTest {

    @Test
    public void testGetValue() {
        // Normal value
        ConfigValue cv = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withOrdinal(100)
                .build();
        assertEquals("myValue", cv.getValue());

        // Null value should be returned as‑is
        ConfigValue cvNull = ConfigValue.builder()
                .withName("my.prop")
                .withValue(null)
                .withSourceName("mySource")
                .withOrdinal(100)
                .build();
        assertNull(cvNull.getValue());
    }
}
