package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_SUTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("original")
                .withRawValue("originalRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Change only the value using withValue(...)
        ConfigValue changed = original.withValue("newValue");

        // Verify a new instance is returned
        assertNotSame("withValue should return a new ConfigValue instance", original, changed);

        // Verify the value has been replaced
        assertEquals("newValue", changed.getValue());

        // Verify all other attributes are unchanged
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());
        assertEquals(original.getSourceOrdinal(), changed.getSourceOrdinal());
    }
}
