package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a ConfigValue with a known name
        String expectedName = "my.test.property";
        ConfigValue configValue = new ConfigValueImpl(
                expectedName,          // name
                "someValue",           // value
                "rawValue",            // raw value
                "testSource",          // source name
                100                    // source ordinal
        );

        // Act: retrieve the name via the getter
        String actualName = configValue.getName();

        // Assert: the returned name matches the one supplied at construction
        assertEquals("ConfigValue#getName() should return the name supplied to the constructor",
                     expectedName, actualName);
    }
}
