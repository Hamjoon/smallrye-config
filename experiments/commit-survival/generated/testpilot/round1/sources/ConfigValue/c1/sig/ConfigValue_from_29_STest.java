package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ProfileConfigSourceInterceptor;
import io.smallrye.config.ConfigValidationException;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_from_29_STest {

    @Test
    public void testFrom() {
        // Build an original ConfigValue
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // Use the from() method to obtain a pre‑populated builder
        ConfigValue.ConfigValueBuilder builder = original.from();

        // Change one property via the builder
        builder.withValue("456");

        // Build the new ConfigValue
        ConfigValue modified = builder.build();

        // Original must stay unchanged
        assertEquals("my.prop", original.getName());
        assertEquals("123", original.getValue());
        assertEquals("mySource", original.getConfigSourceName());
        assertEquals(100, original.getConfigSourceOrdinal());

        // Modified must reflect the change while keeping the other properties identical
        assertEquals("my.prop", modified.getName());
        assertEquals("456", modified.getValue());
        assertEquals("mySource", modified.getConfigSourceName());
        assertEquals(100, modified.getConfigSourceOrdinal());
    }
}
