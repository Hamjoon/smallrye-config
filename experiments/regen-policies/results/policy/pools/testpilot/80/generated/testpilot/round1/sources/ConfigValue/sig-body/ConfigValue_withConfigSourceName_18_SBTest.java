package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_18_SBTest {

    @Test
    public void testWithConfigSourceName() {
        // Create an original ConfigValue with a known set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withConfigSourceName("source1")
                .withConfigSourceOrdinal(100)
                .build();

        // Change only the config source name
        ConfigValue changed = original.withConfigSourceName("source2");

        // Verify that the config source name was updated
        assertEquals("source2", changed.getConfigSourceName());

        // Verify that all other attributes remain identical
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getConfigSourceOrdinal(), changed.getConfigSourceOrdinal());

        // Ensure the original instance is unchanged
        assertEquals("source1", original.getConfigSourceName());
    }
}
