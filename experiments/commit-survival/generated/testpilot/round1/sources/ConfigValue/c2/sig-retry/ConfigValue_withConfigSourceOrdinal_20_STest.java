package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_20_STest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Create an original ConfigValue with known properties (source name omitted because the builder
        // in the current SmallRye Config version does not expose a withSourceName method)
        ConfigValue original = ConfigValue.builder()
                .withName("test.property")
                .withValue("someValue")
                .withRawValue("someRaw")
                .withSourceOrdinal(100)
                .build();

        // Change the source ordinal using the method under test
        int newOrdinal = 200;
        ConfigValue changed = original.withConfigSourceOrdinal(newOrdinal);

        // The original instance must stay unchanged
        assertEquals(100, original.getSourceOrdinal());

        // The returned instance must reflect the new ordinal
        assertEquals(newOrdinal, changed.getSourceOrdinal());

        // All other attributes must be identical
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getSourceName(), changed.getSourceName());

        // The method should return a new ConfigValue, not the same instance
        assertNotSame(original, changed);
    }
}
