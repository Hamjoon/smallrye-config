package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_22_SBTest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue with a known line number and other attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withLineNumber(5)
                .build();

        // Invoke the method under test
        ConfigValue withNewLine = original.withLineNumber(10);

        // Verify that the new ConfigValue has the requested line number
        assertEquals(10, withNewLine.getLineNumber());

        // Verify that all other properties are unchanged
        assertEquals(original.getName(), withNewLine.getName());
        assertEquals(original.getValue(), withNewLine.getValue());
        assertEquals(original.getConfigSourceName(), withNewLine.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), withNewLine.getConfigSourceOrdinal());

        // Ensure the original instance is not mutated
        assertEquals(5, original.getLineNumber());
    }
}
