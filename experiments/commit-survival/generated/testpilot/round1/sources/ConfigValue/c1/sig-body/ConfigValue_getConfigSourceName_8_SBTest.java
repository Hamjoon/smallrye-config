package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;   // concrete implementation of ConfigValue
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getConfigSourceName_8_SBTest {

    @Test
    public void testGetConfigSourceName() {
        // Arrange: create a ConfigValue with a known config source name
        String expectedSourceName = "my-config-source";
        ConfigValue configValue = new ConfigValueImpl(
                "some.property",          // property name
                "someValue",              // property value
                expectedSourceName,       // config source name
                200);                     // config source ordinal (irrelevant for this test)

        // Act: retrieve the config source name
        String actualSourceName = configValue.getConfigSourceName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("Config source name should be returned unchanged",
                     expectedSourceName, actualSourceName);
    }
}
