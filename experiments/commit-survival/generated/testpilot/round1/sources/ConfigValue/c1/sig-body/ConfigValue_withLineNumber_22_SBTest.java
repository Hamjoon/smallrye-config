package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withLineNumber_22_SBTest {

    @Test
    public void testWithLineNumber() {
        // Create an original ConfigValue with a known line number
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withSourceName("mySource")
                .withSourceOrdinal(200)
                .withLineNumber(10)
                .build();

        // Change the line number using the method under test
        int newLineNumber = 99;
        ConfigValue updated = original.withLineNumber(newLineNumber);

        // Verify that the original instance is unchanged
        assertEquals(10, original.getLineNumber());

        // Verify that the new instance has the requested line number
        assertEquals(newLineNumber, updated.getLineNumber());

        // Verify that all other properties are preserved
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());

        // Ensure a new instance is returned (not the same object)
        assertNotSame(original, updated);
    }
}
