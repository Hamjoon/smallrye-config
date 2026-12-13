package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: create a ConfigValue with a known config source name using the public builder API
        String expectedSourceName = "my-config-source";

        ConfigValue configValue = ConfigValue.builder()
                .withName("some.property")          // property name
                .withValue("someValue")              // property value
                .withConfigSourceName(expectedSourceName) // config source name
                .withConfigSourceOrdinal(200)       // config source ordinal (irrelevant for this test)
                .build();

        // Act: retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("Config source name should be returned unchanged",
                     expectedSourceName, actualSourceName);
    }
}
