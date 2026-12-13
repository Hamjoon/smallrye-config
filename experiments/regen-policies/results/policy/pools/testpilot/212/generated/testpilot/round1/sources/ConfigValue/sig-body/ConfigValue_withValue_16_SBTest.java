package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withValue_16_SBTest {

    @Test
    public void testWithValue() {
        // Build an original ConfigValue with a full set of attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("oldValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .withProfile("dev")
                .build();

        // Replace the value with a new non‑null value
        ConfigValue replaced = original.withValue("newValue");

        // The original instance must stay unchanged
        assertEquals("oldValue", original.getValue());

        // The new instance must contain the new value
        assertEquals("newValue", replaced.getValue());

        // All other attributes must be identical between the two instances
        assertEquals(original.getName(), replaced.getName());
        assertEquals(original.getConfigSourceName(), replaced.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), replaced.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), replaced.getProfile());

        // The method must return a different object (not the same reference)
        assertNotSame(original, replaced);

        // Also verify that a null value can be set (the API permits it)
        ConfigValue nullified = original.withValue(null);
        assertNull(nullified.getValue());

        // The rest of the fields must still be copied correctly
        assertEquals(original.getName(), nullified.getName());
        assertEquals(original.getConfigSourceName(), nullified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), nullified.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), nullified.getProfile());
    }
}
