package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: build a ConfigValue with a known name
        String expectedName = "my.test.property";
        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue("someValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(100)
                .build();

        // Act & Assert: verify that getName() returns the name supplied to the builder
        assertEquals("The ConfigValue name should match the one set via the builder",
                expectedName, configValue.getName());
    }
}
