package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_21_SBTest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue with known properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(5)
                .build();

        // Apply withLineNumber to obtain a new ConfigValue
        int newLineNumber = 42;
        ConfigValue updated = original.withLineNumber(newLineNumber);

        // Verify that the new ConfigValue has the requested line number
        assertEquals("Line number should be updated", newLineNumber, updated.getLineNumber());

        // Verify that all other properties are unchanged
        assertEquals("Name should stay the same", original.getName(), updated.getName());
        assertEquals("Value should stay the same", original.getValue(), updated.getValue());
        assertEquals("Source name should stay the same", original.getSourceName(), updated.getSourceName());
        assertEquals("Source ordinal should stay the same", original.getSourceOrdinal(), updated.getSourceOrdinal());

        // Ensure the original instance is not mutated
        assertEquals("Original line number must remain unchanged", 5, original.getLineNumber());
    }
}
