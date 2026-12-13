package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_21_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with known data
        ConfigValue original = new ConfigValue(
                "my.prop",               // name
                "value",                 // value
                "raw",                   // rawValue
                "source",                // sourceName
                100,                     // sourceOrdinal
                "configSource",          // configSourceName
                200,                     // configSourceOrdinal
                10);                     // configSourcePosition

        // Apply the method under test
        ConfigValue updated = original.withConfigSourcePosition(99);

        // The original instance must stay unchanged
        assertEquals(10, original.getConfigSourcePosition());

        // The returned instance must be a different object
        assertNotSame(original, updated);

        // All other properties must be preserved
        assertEquals("my.prop", updated.getName());
        assertEquals("value", updated.getValue());
        assertEquals("raw", updated.getRawValue());
        assertEquals("source", updated.getSourceName());
        assertEquals(100, updated.getSourceOrdinal());
        assertEquals("configSource", updated.getConfigSourceName());
        assertEquals(200, updated.getConfigSourceOrdinal());

        // The config source position must be the new value
        assertEquals(99, updated.getConfigSourcePosition());
    }
}
