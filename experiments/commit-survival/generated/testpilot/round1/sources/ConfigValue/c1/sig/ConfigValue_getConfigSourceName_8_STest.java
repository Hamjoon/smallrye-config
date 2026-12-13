package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_STest {

    @Test
    public void testGetConfigSourceName() {
        // Normal case – a non‑null source name should be returned unchanged
        String expectedSourceName = "mySource";
        ConfigValue value = new ConfigValue(
                "my.prop",          // name
                "value",            // value
                "raw",              // raw value
                expectedSourceName,// config source name
                100,                // config source ordinal
                null);              // profile (not relevant for this test)

        assertEquals("The config source name should match the one supplied to the constructor",
                expectedSourceName, value.getConfigSourceName());

        // Edge case – when the source name is null the getter should also return null
        ConfigValue nullSourceValue = new ConfigValue(
                "my.prop2",
                "value2",
                "raw2",
                null,               // config source name is null
                200,
                null);

        assertNull("The config source name should be null when constructed with a null source name",
                nullSourceValue.getConfigSourceName());
    }
}
