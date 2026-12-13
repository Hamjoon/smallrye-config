package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_17_STest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("oldValue")
                .withRawValue("oldRaw")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Change only the value using withValue(...)
        ConfigValue updated = original.withValue("newValue");

        // The new ConfigValue must contain the new value
        assertEquals("newValue", updated.getValue());

        // All other attributes must be unchanged
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getSourceName(), updated.getSourceName());
        assertEquals(original.getSourceOrdinal(), updated.getSourceOrdinal());
        assertEquals(original.getProfile(), updated.getProfile());

        // The original instance must remain unchanged (immutability)
        assertEquals("oldValue", original.getValue());
    }
}
