package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_STest {

    @Test
    public void testGetConfigSourceName() {
        // ConfigValue with an explicit source name
        ConfigValue withSource = ConfigValue.builder()
                .withName("example.prop")
                .withValue("exampleValue")
                .withConfigSourceName("myConfigSource")
                .build();

        // ConfigValue without a source name (should be null)
        ConfigValue withoutSource = ConfigValue.builder()
                .withName("another.prop")
                .withValue("anotherValue")
                .build();

        // Verify the source name is correctly returned when set
        assertEquals("myConfigSource", withSource.getConfigSourceName());

        // Verify the source name is null when not set
        assertNull(withoutSource.getConfigSourceName());
    }
}
