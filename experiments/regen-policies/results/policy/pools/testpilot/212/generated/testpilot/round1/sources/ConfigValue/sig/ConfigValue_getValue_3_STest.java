package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Arrange: create a ConfigValue instance with a known value
        String expectedName = "my.prop";
        String expectedValue = "expectedValue";
        String rawValue = "rawValue";
        String sourceName = "mySource";
        int sourceOrdinal = 100;

        ConfigValue configValue = new ConfigValueImpl(
                expectedName,
                expectedValue,
                rawValue,
                sourceName,
                sourceOrdinal
        );

        // Act: retrieve the value via getValue()
        String actualValue = configValue.getValue();

        // Assert: the returned value matches the one supplied at construction
        assertEquals("ConfigValue#getValue() should return the value supplied at construction",
                expectedValue, actualValue);
    }
}
