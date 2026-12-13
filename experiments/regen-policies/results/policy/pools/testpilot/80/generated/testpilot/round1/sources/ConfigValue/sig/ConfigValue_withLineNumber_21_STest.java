package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_21_STest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue instance with a known line number
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "value",            // value
                "rawValue",         // raw value
                "mySource",         // source name
                100,                // source ordinal
                10                  // line number
        );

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
