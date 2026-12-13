package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_STest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: create a ConfigValue with a known source name using the builder API
        String expectedSourceName = "my-config-source";

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")                 // property name
                .withValue("myValue")                 // resolved value
                .withRawValue("myRawValue")           // raw value
                .withConfigSourceName(expectedSourceName) // config source name
                .withConfigSourceOrdinal(200)         // config source ordinal
                .build();

        // Act: retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("The config source name should be returned unchanged",
                expectedSourceName, actualSourceName);
    }
}
