package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_20_SBTest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with a known set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withConfigSourcePosition(1)
                .withProfile("dev")
                .build();

        // Change only the config source position
        int newPosition = 42;
        ConfigValue updated = original.withConfigSourcePosition(newPosition);

        // Verify that the new ConfigValue has the requested position
        assertEquals("Config source position should be updated",
                newPosition, updated.getConfigSourcePosition());

        // Verify that all other attributes are unchanged
        assertEquals("Name should be unchanged", original.getName(), updated.getName());
        assertEquals("Value should be unchanged", original.getValue(), updated.getValue());
        assertEquals("Raw value should be unchanged", original.getRawValue(), updated.getRawValue());
        assertEquals("Source name should be unchanged", original.getSourceName(), updated.getSourceName());
        assertEquals("Source ordinal should be unchanged", original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals("Profile should be unchanged", original.getProfile(), updated.getProfile());

        // Ensure the original instance is not mutated
        assertEquals("Original config source position must stay the same", 1, original.getConfigSourcePosition());
    }
}
