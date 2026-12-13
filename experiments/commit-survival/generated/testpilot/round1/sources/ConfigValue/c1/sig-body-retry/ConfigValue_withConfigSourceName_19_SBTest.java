package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_19_SBTest {

    @Test
    public void testWithConfigSourceName() {
        // Build an original ConfigValue with a known set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("oldSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Change only the config source name
        ConfigValue changed = original.withConfigSourceName("newSource");

        // The new instance must have the new config source name
        assertEquals("newSource", changed.getConfigSourceName());

        // All other properties must stay the same
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), changed.getConfigSourceOrdinal());

        // The original instance must remain unchanged
        assertEquals("oldSource", original.getConfigSourceName());
    }
}
