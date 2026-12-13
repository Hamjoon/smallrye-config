package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SUTest {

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

        // Act: retrieve the name
        String actualName = configValue.getName();

        // Assert: the name returned matches the one supplied to the builder
        assertEquals("ConfigValue#getName() should return the name set in the builder",
                expectedName, actualName);
    }
}
