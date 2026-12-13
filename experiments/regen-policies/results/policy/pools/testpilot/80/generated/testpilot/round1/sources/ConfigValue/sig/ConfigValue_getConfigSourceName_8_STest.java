package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_STest {

    @Test
    public void testGetConfigSourceName() {
        // ConfigValue with a non‑null config source name
        ConfigValue withSource = ConfigValue.builder()
                .withName("example.prop")
                .withValue("value")
                .withRawValue("rawValue")
                .withConfigSourceName("myConfigSource")
                .withConfigSourceOrdinal(300)
                .build();

        assertEquals("myConfigSource", withSource.getConfigSourceName());

        // ConfigValue with a null config source name (should return null)
        ConfigValue withoutSource = ConfigValue.builder()
                .withName("another.prop")
                .withValue("other")
                .withRawValue("otherRaw")
                .withConfigSourceName(null)
                .withConfigSourceOrdinal(100)
                .build();

        assertNull(withoutSource.getConfigSourceName());
    }
}
