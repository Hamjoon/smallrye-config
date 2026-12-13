package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_withConfigSourceName_18_SBTest {

    @Test
    public void testWithConfigSourceName() {
        // Create an original ConfigValue with a full set of properties
        ConfigValue original = ConfigValue.builder()
                .withName("my.prop")
                .withValue("123")
                .withConfigSourceName("source1")
                .withConfigSourceOrdinal(100)
                .withProfile("dev")
                .build();

        // Change only the config source name
        ConfigValue modified = original.withConfigSourceName("source2");

        // Verify that the new ConfigValue has the updated config source name
        assertEquals("my.prop", modified.getName());
        assertEquals("123", modified.getValue());
        assertEquals("source2", modified.getConfigSourceName());
        assertEquals(100, modified.getConfigSourceOrdinal());
        assertEquals("dev", modified.getProfile());

        // Ensure the original ConfigValue is unchanged (immutability)
        assertEquals("source1", original.getConfigSourceName());
    }
}
