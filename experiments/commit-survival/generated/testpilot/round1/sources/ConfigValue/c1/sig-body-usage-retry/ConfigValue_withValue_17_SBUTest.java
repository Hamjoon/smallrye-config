package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SBUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a set of properties.
        // The builder in the version used for the test does not expose a
        // withSourceName method, so we omit it – the source name will be null.
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withRawValue("raw")
                .withSourceOrdinal(100)
                .build();

        // Invoke withValue – should return a new instance with the supplied value.
        ConfigValue changed = original.withValue("newValue");

        // Original instance must stay unchanged (immutability).
        assertEquals("original", original.getValue());

        // The new instance must contain the new value.
        assertEquals("newValue", changed.getValue());

        // All other attributes must be identical between the two instances.
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());
        assertEquals(original.getSourceOrdinal(), changed.getSourceOrdinal());

        // Verify that passing a null value is also handled correctly.
        ConfigValue nullChanged = original.withValue(null);
        assertNull(nullChanged.getValue());

        // Other attributes must still be preserved.
        assertEquals(original.getName(), nullChanged.getName());
        assertEquals(original.getRawValue(), nullChanged.getRawValue());
        assertEquals(original.getSourceName(), nullChanged.getSourceName());
        assertEquals(original.getSourceOrdinal(), nullChanged.getSourceOrdinal());
    }
}
