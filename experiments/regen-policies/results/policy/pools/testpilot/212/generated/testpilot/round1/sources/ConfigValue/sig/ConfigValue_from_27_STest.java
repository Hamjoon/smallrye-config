package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValue.ConfigValueBuilder;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_from_27_STest {

    @Test
    public void testFrom() {
        // Build an original ConfigValue with known data
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("originalValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(123)
                .build();

        // Obtain a builder from the original instance
        ConfigValueBuilder builder = original.from();

        // Build a copy without changing anything
        ConfigValue copy = builder.build();

        // The copy must contain exactly the same data as the original
        assertEquals(original.getName(), copy.getName());
        assertEquals(original.getValue(), copy.getValue());
        assertEquals(original.getConfigSourceName(), copy.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), copy.getConfigSourceOrdinal());

        // Modify the builder and ensure the original stays unchanged
        builder.withValue("newValue");
        ConfigValue modified = builder.build();

        assertEquals("newValue", modified.getValue());
        // original must still hold the original value
        assertEquals("originalValue", original.getValue());
        // other fields must remain identical
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getConfigSourceOrdinal(), modified.getConfigSourceOrdinal());
    }
}
