package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_21_SBTest {

    @Test
    public void testWithConfigSourcePosition() {
        // Build an original ConfigValue with a known position
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .withProfile("dev")
                .build();

        // Change the position using the method under test
        ConfigValue modified = original.withConfigSourcePosition(10);

        // The original instance must stay unchanged
        assertEquals("Original config source position must remain unchanged", 5,
                original.getConfigSourcePosition());

        // The new instance must have the new position
        assertEquals("Modified config source position must be the supplied value", 10,
                modified.getConfigSourcePosition());

        // The two instances must be different objects
        assertNotSame("withConfigSourcePosition should return a new ConfigValue instance", original, modified);

        // All other properties must be identical
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), modified.getProfile());
    }
}
