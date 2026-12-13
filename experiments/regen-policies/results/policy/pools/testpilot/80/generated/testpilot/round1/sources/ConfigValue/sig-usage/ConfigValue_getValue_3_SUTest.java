package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_getValue_3_SUTest {

    @Test
    public void testGetValue() {
        // Normal case – a non‑null value should be returned unchanged
        ConfigValue cv = new ConfigValueImpl(
                "test.key",          // name
                "testValue",         // value
                "rawTestValue",      // raw value
                "testSource",        // source name
                250);                // source ordinal
        assertEquals("testValue", cv.getValue());

        // Edge case – when the value is null the getter must also return null
        ConfigValue cvNull = new ConfigValueImpl(
                "null.key",
                null,
                null,
                "testSource",
                250);
        assertNull(cvNull.getValue());
    }
}
