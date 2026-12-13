package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a ConfigValue instance with a known name
        String expectedName = "my.test.property";
        ConfigValue configValue = new ConfigValue(
                expectedName,          // name
                "someValue",           // value
                "testSource",          // source name
                100                    // source ordinal
        );

        // Act: retrieve the name via the getter
        String actualName = configValue.getName();

        // Assert: the returned name must match the one supplied to the constructor
        assertEquals("ConfigValue#getName() should return the name supplied at construction",
                     expectedName, actualName);
    }
}
