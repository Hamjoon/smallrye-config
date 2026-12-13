package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_from_27_SUTest {

    @Test
    public void testFrom() {
        // Build an original ConfigValue instance
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Use the from() method to obtain a builder pre‑populated with the original values
        ConfigValue copy = original.from().build();

        // Verify that the copy contains exactly the same data as the original
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());
        assertEquals(original.getProfile(), copy.getProfile());

        // Modify a property via the builder returned by from() and ensure it does not affect the original
        ConfigValue modified = original.from()
                .withValue("456")
                .build();

        assertEquals("456", modified.getValue());
        assertEquals("123", original.getValue()); // original stays unchanged
        assertNotEquals(original.getValue(), modified.getValue());
    }
}
