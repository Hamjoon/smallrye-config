package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_21_STest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue with a known line number
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "myValue",          // value
                "myRaw",            // raw value
                "mySource",         // source name
                123,                // source ordinal
                5);                 // line number

        // Change the line number using the method under test
        ConfigValue changed = original.withLineNumber(42);

        // Verify that a new instance is returned
        assertNotSame("withLineNumber should return a new ConfigValue instance", original, changed);

        // Verify that all other properties are unchanged
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());
        assertEquals(original.getSourceOrdinal(), changed.getSourceOrdinal());

        // Verify that the line number has been updated only on the new instance
        assertEquals(42, changed.getLineNumber());
        assertEquals(5, original.getLineNumber());
    }
}
