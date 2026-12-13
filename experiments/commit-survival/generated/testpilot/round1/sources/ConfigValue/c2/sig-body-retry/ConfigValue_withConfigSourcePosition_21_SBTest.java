package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourcePosition_21_SBTest {

    @Test
    public void testWithConfigSourcePosition() {
        // Create an original ConfigValue with a known position.
        // Note: the builder does not expose a withSourceName method in the current
        // SmallRye Config version, so we omit it. The source name will be null,
        // which is fine for this test because we only verify that it remains
        // unchanged after calling withConfigSourcePosition().
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("rawValue")
                // .withSourceName("mySource")   // not available in this version
                .withSourceOrdinal(100)
                .withConfigSourcePosition(5)
                .build();

        // Change the config source position.
        ConfigValue changed = original.withConfigSourcePosition(10);

        // Verify that the new instance has the updated position.
        assertEquals("Config source position should be updated", 10, changed.getConfigSourcePosition());

        // Verify that all other attributes are unchanged.
        assertEquals("Name should be unchanged", original.getName(), changed.getName());
        assertEquals("Value should be unchanged", original.getValue(), changed.getValue());
        assertEquals("Raw value should be unchanged", original.getRawValue(), changed.getRawValue());
        assertEquals("Source name should be unchanged (both null)", original.getSourceName(), changed.getSourceName());
        assertEquals("Source ordinal should be unchanged", original.getSourceOrdinal(), changed.getSourceOrdinal());

        // Verify that the original instance is immutable and still holds the old position.
        assertEquals("Original config source position must remain unchanged", 5, original.getConfigSourcePosition());
    }
}
