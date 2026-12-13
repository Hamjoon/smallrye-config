package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getName_1_SBTest {

    @Test
    public void testGetName() {
        // Arrange: create a ConfigValue instance with a known name using the builder
        String expectedName = "my.test.property";
        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)          // name
                .withValue("someValue")          // value
                .withSourceName("testSource")    // source name
                .withSourceOrdinal(100)          // source ordinal
                .build();

        // Act: retrieve the name via the getter
        String actualName = configValue.getName();

        // Assert: the returned name must match the one supplied to the builder
        assertEquals("ConfigValue#getName() should return the name supplied at construction",
                expectedName, actualName);
    }
}
