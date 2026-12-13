package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_STest {

    @Test
    public void testWithValue() {
        // Create an original ConfigValue instance with known metadata
        ConfigValue original = new ConfigValue(
                "my.prop",          // name
                "oldValue",         // value
                "rawOldValue",      // rawValue
                "mySource",         // sourceName
                100                 // sourceOrdinal
        );

        // Invoke withValue to obtain a new instance with a different value
        ConfigValue updated = original.withValue("newValue");

        // Verify that the new instance reflects the supplied value
        assertEquals("newValue", updated.getValue());

        // Verify that all other properties are unchanged
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());

        // Verify that the original instance remains unchanged (immutability)
        assertEquals("oldValue", original.getValue());
    }
}
