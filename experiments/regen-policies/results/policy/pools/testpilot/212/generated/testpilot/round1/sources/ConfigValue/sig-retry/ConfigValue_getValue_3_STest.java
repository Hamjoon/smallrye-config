package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a ConfigValue instance with a known value using the builder
        String expectedName = "my.prop";
        String expectedValue = "expectedValue";
        String rawValue = "rawValue";
        String sourceName = "mySource";
        int sourceOrdinal = 100;

        ConfigValue configValue = ConfigValue.builder()
                .withName(expectedName)
                .withValue(expectedValue)
                .withRawValue(rawValue)
                .withSourceName(sourceName)
                .withSourceOrdinal(sourceOrdinal)
                .build();

        // Act: retrieve the value via getValue()
        String actualValue = configValue.getValue();

        // Assert: the returned value matches the one supplied at construction
        assertEquals("ConfigValue#getValue() should return the value supplied at construction",
                expectedValue, actualValue);
    }
}
