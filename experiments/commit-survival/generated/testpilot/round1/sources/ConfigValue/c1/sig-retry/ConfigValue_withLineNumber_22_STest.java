package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_22_STest {

    @Test
    public void testWithLineNumber() {
        // Arrange: create a ConfigValue with a known line number (-1 indicates “unknown”)
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("myValue")         // value
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                // line number defaults to -1 (unknown) when not set
                .build();

        // Act: produce a new ConfigValue with a specific line number
        ConfigValue withLine = original.withLineNumber(42);

        // Assert: the new instance carries the supplied line number
        assertEquals(42, withLine.getLineNumber());

        // Assert: all other properties are unchanged
        assertEquals("my.prop", withLine.getName());
        assertEquals("myValue", withLine.getValue());
        assertEquals("mySource", withLine.getSourceName());
        assertEquals(100, withLine.getSourceOrdinal());

        // Assert: the original instance remains unchanged (immutability)
        assertEquals(-1, original.getLineNumber());
    }
}
