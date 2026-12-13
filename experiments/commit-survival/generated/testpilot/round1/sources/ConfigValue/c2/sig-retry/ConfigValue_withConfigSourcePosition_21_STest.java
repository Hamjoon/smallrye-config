package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_21_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with known data using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")                 // name
                .withValue("value")                  // value
                .withRawValue("raw")                 // rawValue
                .withSourceName("source")            // sourceName
                .withSourceOrdinal(100)              // sourceOrdinal
                .withConfigSourceName("configSource") // configSourceName
                .withConfigSourceOrdinal(200)       // configSourceOrdinal
                .withConfigSourcePosition(10)        // configSourcePosition
                .build();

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
