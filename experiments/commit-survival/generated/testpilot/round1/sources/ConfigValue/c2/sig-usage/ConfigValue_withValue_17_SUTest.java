package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original-value")
                .withRawValue("original-raw")
                .withSourceName("my-source")
                .withSourceOrdinal(123)
                .build();

        // Change only the value using withValue(...)
        ConfigValue changed = original.withValue("new-value");

        // The returned instance must be a different object
        assertNotSame("withValue should return a new ConfigValue instance", original, changed);

        // The value must be the one supplied to withValue
        assertEquals("The value should be replaced by the new one", "new-value", changed.getValue());

        // All other properties must stay unchanged
        assertEquals("Name must be preserved", original.getName(), changed.getName());
        assertEquals("Raw value must be preserved", original.getRawValue(), changed.getRawValue());
        assertEquals("Source name must be preserved", original.getSourceName(), changed.getSourceName());
        assertEquals("Source ordinal must be preserved", original.getSourceOrdinal(), changed.getSourceOrdinal());

        // The original instance must remain unchanged
        assertEquals("Original value must stay the same", "original-value", original.getValue());
    }
}
