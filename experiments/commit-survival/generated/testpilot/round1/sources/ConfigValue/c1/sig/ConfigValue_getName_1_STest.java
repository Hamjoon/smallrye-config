package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_STest {

    @Test
    public void testGetName() {
        // Arrange: create a ConfigValue instance with a known name
        String expectedName = "my.test.property";
        ConfigValue configValue = ConfigValue.of(expectedName, "someValue", 100, "mySource");

        // Act: retrieve the name via the getter
        String actualName = configValue.getName();

        // Assert: the returned name must match the one supplied at construction
        assertEquals("ConfigValue#getName() should return the name supplied to the instance",
                     expectedName, actualName);
    }
}
