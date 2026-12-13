package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_22_STest {

    @Test
    public void testWithLineNumber() {
        // Arrange: create a ConfigValue with a known line number (0) using the builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("myValue")         // value
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(123)       // source ordinal
                .withLineNumber(0)            // line number
                .build();

        // Act: create a new ConfigValue with a different line number
        int newLineNumber = 42;
        ConfigValue withNewLine = original.withLineNumber(newLineNumber);

        // Assert: a new instance is returned
        assertNotSame("withLineNumber should return a new ConfigValue instance", original, withNewLine);

        // Assert: the line number is updated
        assertEquals("Line number should be updated to the supplied value", newLineNumber,
                withNewLine.getLineNumber());

        // Assert: all other properties remain unchanged
        assertEquals("Name must stay the same", original.getName(), withNewLine.getName());
        assertEquals("Value must stay the same", original.getValue(), withNewLine.getValue());
        assertEquals("Source name must stay the same", original.getSourceName(),
                withNewLine.getSourceName());
        assertEquals("Source ordinal must stay the same", original.getSourceOrdinal(),
                withNewLine.getSourceOrdinal());
    }
}
