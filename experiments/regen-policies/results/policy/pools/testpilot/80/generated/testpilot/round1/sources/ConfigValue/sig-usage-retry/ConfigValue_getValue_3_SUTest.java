package io.smallrye.config;

import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Normal case – a non‑null value should be returned unchanged
        ConfigValue cv = ConfigValue.builder()
                .withName("test.key")          // name
                .withValue("testValue")        // value
                .withRawValue("rawTestValue")  // raw value
                .withSourceName("testSource")  // source name
                .withSourceOrdinal(250)        // source ordinal
                .build();
        assertEquals("testValue", cv.getValue());

        // Edge case – when the value is null the getter must also return null
        ConfigValue cvNull = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)
                .withRawValue(null)
                .withSourceName("testSource")
                .withSourceOrdinal(250)
                .build();
        assertNull(cvNull.getValue());
    }
}
