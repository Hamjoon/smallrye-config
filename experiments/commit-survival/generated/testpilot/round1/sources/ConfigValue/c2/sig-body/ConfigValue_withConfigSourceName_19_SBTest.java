package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_19_SBTest {

    @Test
    public void testWithConfigSourceName() {
        // Create an original ConfigValue with a known set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withRawValue("123")
                .withConfigSourceName("originalSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Change only the config source name
        ConfigValue changed = original.withConfigSourceName("newSource");

        // Verify that the new ConfigValue has the new source name
        assertEquals("newSource", changed.getConfigSourceName());

        // Verify that all other properties are unchanged
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), changed.getConfigSourceOrdinal());

        // Verify that the original instance is untouched
        assertEquals("originalSource", original.getConfigSourceName());
    }
}
