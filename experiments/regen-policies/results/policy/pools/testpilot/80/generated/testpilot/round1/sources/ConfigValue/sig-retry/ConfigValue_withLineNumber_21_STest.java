package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_21_STest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue instance with a known line number using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("value")           // value
                .withRawValue("rawValue")     // raw value
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                .withLineNumber(10)           // line number
                .build();

        // Verify the original line number is as expected
        assertEquals(10, original.getLineNumber());

        // Create a new ConfigValue with a different line number using the method under test
        ConfigValue withNewLine = original.withLineNumber(42);

        // The new instance must have the new line number
        assertEquals(42, withNewLine.getLineNumber());

        // All other properties must be unchanged
        assertEquals(original.getName(), withNewLine.getName());
        assertEquals(original.getValue(), withNewLine.getValue());
        assertEquals(original.getRawValue(), withNewLine.getRawValue());
        assertEquals(original.getSourceName(), withNewLine.getSourceName());
        assertEquals(original.getSourceOrdinal(), withNewLine.getSourceOrdinal());

        // The original instance must remain unchanged (immutability check)
        assertEquals(10, original.getLineNumber());
    }
}
