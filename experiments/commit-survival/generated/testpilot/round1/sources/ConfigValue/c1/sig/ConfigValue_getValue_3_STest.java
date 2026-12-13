package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Build a ConfigValue with a non‑null value and verify that getValue() returns it.
        ConfigValue withValue = ConfigValue.builder()
                .withName("test.key")
                .withValue("expectedValue")
                .withRawValue("rawValue")
                .withSourceName("testSource")
                .withSourceOrdinal(100)
                .build();

        assertEquals("expectedValue", withValue.getValue());
        assertSame("expectedValue", withValue.getValue());

        // Build a ConfigValue with a null value and verify that getValue() returns null.
        ConfigValue withNull = ConfigValue.builder()
                .withName("null.key")
                .withValue(null)
                .withRawValue(null)
                .withSourceName("nullSource")
                .withSourceOrdinal(200)
                .build();

        assertNull(withNull.getValue());
    }
}
