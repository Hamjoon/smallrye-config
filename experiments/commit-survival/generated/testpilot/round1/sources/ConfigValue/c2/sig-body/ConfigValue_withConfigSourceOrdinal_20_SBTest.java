package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_20_SBTest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Build an original ConfigValue with a known ordinal and other attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("value")
                .withRawValue("raw")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Change the ordinal using the method under test
        ConfigValue changed = original.withConfigSourceOrdinal(200);

        // Verify that the new ConfigValue has the updated ordinal
        assertEquals(200, changed.getConfigSourceOrdinal());

        // Verify that all other properties are unchanged
        assertEquals(original.getName(), changed.getName());
        assertEquals(original.getValue(), changed.getValue());
        assertEquals(original.getRawValue(), changed.getRawValue());
        assertEquals(original.getConfigSourceName(), changed.getConfigSourceName());
        assertEquals(original.getProfile(), changed.getProfile());

        // Also ensure the original instance still holds the original ordinal
        assertEquals(100, original.getConfigSourceOrdinal());
    }
}
