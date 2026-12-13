package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_STest {

    @Test
    public void testGetConfigSourceName() {
        // Normal case – a non‑null source name should be returned unchanged
        String expectedSourceName = "mySource";
        ConfigValue value = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("value")                // value
                .withRawValue("raw")                // raw value
                .withConfigSourceName(expectedSourceName) // config source name
                .withConfigSourceOrdinal(100)      // config source ordinal
                .build();

        assertEquals(
                "The config source name should match the one supplied to the builder",
                expectedSourceName,
                value.getConfigSourceName()
        );

        // Edge case – when the source name is null the getter should also return null
        ConfigValue nullSourceValue = ConfigValue.builder()
                .withName("my.prop2")
                .withValue("value2")
                .withRawValue("raw2")
                .withConfigSourceName(null)        // config source name is null
                .withConfigSourceOrdinal(200)
                .build();

        assertNull(
                "The config source name should be null when constructed with a null source name",
                nullSourceValue.getConfigSourceName()
        );
    }
}
