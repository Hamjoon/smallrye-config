package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: create a ConfigValue with a known config source name
        String expectedSourceName = "myConfigSource";
        ConfigValue configValue = new ConfigValue(
                "my.property",          // name
                "myValue",              // value
                "myRawValue",           // raw value
                expectedSourceName,     // config source name
                100                     // config source ordinal
        );

        // Act: retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("Config source name should be returned unchanged", expectedSourceName, actualSourceName);
        assertNotNull("Config source name should not be null", actualSourceName);
    }
}
