package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getValue_3_STest {

    @Test
    public void testGetValue() {
        // Arrange: build a ConfigValue with a known value
        String expectedValue = "expected-config-value";

        ConfigValue configValue = ConfigValue.builder()
                .withName("my.test.property")
                .withValue(expectedValue)
                .withRawValue("raw-" + expectedValue)
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .build();

        // Act: retrieve the value via getValue()
        String actualValue = configValue.getValue();

        // Assert: the returned value matches the one we set
        assertEquals("ConfigValue#getValue() should return the value supplied at build time",
                expectedValue, actualValue);
    }
}
