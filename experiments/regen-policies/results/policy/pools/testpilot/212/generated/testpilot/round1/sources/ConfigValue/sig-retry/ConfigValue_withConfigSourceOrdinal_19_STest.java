package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_19_STest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Create an original ConfigValue (configSourceOrdinal defaults to sourceOrdinal)
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("myValue")         // value
                .withRawValue("myRaw")        // rawValue
                .withSourceName("mySource")   // sourceName
                .withSourceOrdinal(100)       // sourceOrdinal
                .build();

        // Verify the default configSourceOrdinal equals the sourceOrdinal
        assertEquals(100, original.getConfigSourceOrdinal());

        // Create a new ConfigValue with a different configSourceOrdinal
        ConfigValue modified = original.withConfigSourceOrdinal(200);

        // The new instance must reflect the supplied ordinal
        assertEquals(200, modified.getConfigSourceOrdinal());

        // The original sourceOrdinal must stay unchanged
        assertEquals(100, modified.getSourceOrdinal());

        // All other properties must be identical to the original
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getSourceName(), modified.getSourceName());

        // Ensure the original instance has not been mutated
        assertEquals(100, original.getConfigSourceOrdinal());
    }
}
