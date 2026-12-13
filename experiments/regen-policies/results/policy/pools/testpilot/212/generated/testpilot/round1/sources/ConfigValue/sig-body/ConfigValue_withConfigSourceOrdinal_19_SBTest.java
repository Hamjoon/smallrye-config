package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_19_SBTest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // Create an original ConfigValue with a known ordinal and other attributes
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("val")
                .withRawValue("raw")
                .withConfigSourceOrdinal(100)
                .withConfigSourceName("source")
                .withProfile("dev")
                .build();

        // Change the config source ordinal
        int newOrdinal = 200;
        ConfigValue modified = original.withConfigSourceOrdinal(newOrdinal);

        // The new ConfigValue must reflect the new ordinal
        assertEquals(newOrdinal, modified.getConfigSourceOrdinal());

        // All other properties must stay the same
        assertEquals(original.getName(), modified.getName());
        assertEquals(original.getValue(), modified.getValue());
        assertEquals(original.getRawValue(), modified.getRawValue());
        assertEquals(original.getConfigSourceName(), modified.getConfigSourceName());
        assertEquals(original.getProfile(), modified.getProfile());

        // The original instance must remain unchanged
        assertEquals(100, original.getConfigSourceOrdinal());
    }
}
