package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceOrdinal_20_SBTest {

    @Test
    public void testWithConfigSourceOrdinal() {
        // create an original ConfigValue with a known ordinal
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myRaw")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .build();

        // invoke the method under test
        ConfigValue updated = original.withConfigSourceOrdinal(200);

        // the new ConfigValue must have the new ordinal
        assertEquals(200, updated.getConfigSourceOrdinal());

        // all other attributes must stay the same
        assertEquals(original.getName(), updated.getName());
        assertEquals(original.getValue(), updated.getValue());
        assertEquals(original.getRawValue(), updated.getRawValue());
        assertEquals(original.getConfigSourceName(), updated.getConfigSourceName());

        // the original instance must remain unchanged
        assertEquals(100, original.getConfigSourceOrdinal());
    }
}
