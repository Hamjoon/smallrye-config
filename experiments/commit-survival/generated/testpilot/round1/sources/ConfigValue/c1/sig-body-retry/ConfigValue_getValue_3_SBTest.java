package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SBTest {

    @Test
    public void testGetValue() {
        // Normal, non‑null value
        ConfigValue cv = ConfigValue.builder()
                .withName("my.key")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();
        assertEquals("myValue", cv.getValue());

        // Null value should be returned as‑is
        ConfigValue cvNull = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)
                .withRawValue(null)
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .build();
        assertNull(cvNull.getValue());
    }
}
