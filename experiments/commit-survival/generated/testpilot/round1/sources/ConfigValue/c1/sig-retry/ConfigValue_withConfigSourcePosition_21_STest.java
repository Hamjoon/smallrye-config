package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_21_STest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with a known position using the builder API
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")               // name
                .withValue("value")                // value
                .withRawValue("raw")               // rawValue
                .withSourceName("mySource")        // sourceName
                .withSourceOrdinal(100)            // sourceOrdinal
                .withConfigSourcePosition(5)       // configSourcePosition
                .build();

        // Change the position using the method under test
        ConfigValue modified = original.withConfigSourcePosition(10);

        // The returned instance must be a different object
        assertNotSame("withConfigSourcePosition should return a new ConfigValue instance",
                original, modified);

        // All other fields must stay the same
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getSourceName(), modified.getSourceName());
        assertEquals(original.getSourceOrdinal(), modified.getSourceOrdinal());

        // The config source position must be updated
        assertEquals(10, modified.getConfigSourcePosition());

        // The original instance must remain unchanged
        assertEquals(5, original.getConfigSourcePosition());
    }
}
