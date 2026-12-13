package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: create a ConfigValue with a known config source name using the builder
        String expectedSourceName = "myConfigSource";

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.property")          // name
                .withValue("myValue")              // value
                .withRawValue("myRawValue")        // raw value
                .withConfigSourceName(expectedSourceName) // config source name
                .withConfigSourceOrdinal(100)      // config source ordinal
                .build();

        // Act: retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("Config source name should be returned unchanged", expectedSourceName, actualSourceName);
        assertNotNull("Config source name should not be null", actualSourceName);
    }
}
