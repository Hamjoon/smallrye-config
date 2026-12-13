package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: build a ConfigValue with a known config source name
        ConfigValue configValue = ConfigValue.builder()
                .withName("example.property")
                .withValue("exampleValue")
                .withConfigSourceName("myConfigSource")
                .build();

        // Act: retrieve the config source name
        String sourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one we set
        assertEquals("myConfigSource", sourceName);
    }
}
