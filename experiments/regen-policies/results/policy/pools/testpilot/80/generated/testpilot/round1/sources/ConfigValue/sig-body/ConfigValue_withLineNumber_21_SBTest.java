package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_21_SBTest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue with a known line number and other attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withLineNumber(10)
                .build();

        // Invoke the method under test
        ConfigValue withNewLine = original.withLineNumber(20);

        // Verify that a new instance is returned (immutability)
        assertNotSame("withLineNumber should return a new ConfigValue instance", original, withNewLine);

        // Verify that the line number has been updated
        assertEquals("Line number should be updated to the supplied value", 20, withNewLine.getLineNumber());

        // Verify that all other properties remain unchanged
        assertEquals("Name should remain unchanged", original.getName(), withNewLine.getName());
        assertEquals("Value should remain unchanged", original.getValue(), withNewLine.getValue());
        assertEquals("Source name should remain unchanged", original.getSourceName(), withNewLine.getSourceName());
        assertEquals("Source ordinal should remain unchanged", original.getSourceOrdinal(), withNewLine.getSourceOrdinal());

        // Verify that the original instance is untouched
        assertEquals("Original ConfigValue line number must stay the same", 10, original.getLineNumber());
    }
}
