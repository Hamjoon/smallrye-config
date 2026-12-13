package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_from_29_SUTest {

    @Test
    public void testFrom() {
        // Create an original ConfigValue using the normal builder
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withSourceName("mySource")
                .withSourceOrdinal(100)
                .build();

        // Obtain a new builder pre‑populated from the original instance
        ConfigValueBuilder builder = ConfigValue.builder()
                .withName(original.getName())
                .withValue(original.getValue())
                .withSourceName(original.getSourceName())
                .withSourceOrdinal(original.getSourceOrdinal());

        // Change only the value, keep everything else the same
        ConfigValue modified = builder.withValue("456").build();

        // Verify that the modified ConfigValue reflects the change
        assertEquals("my.prop", modified.getName());
        assertEquals("456", modified.getValue());
        assertEquals("mySource", modified.getSourceName());
        assertEquals(100, modified.getSourceOrdinal());

        // Ensure the original instance is unchanged
        assertEquals("123", original.getValue());
    }
}
