package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLineNumber_11_STest {

    @Test
    public void testGetLineNumber() {
        // Arrange: build a ConfigValue with a known line number
        ConfigValue configValue = ConfigValue.builder()
                .withName("test.property")
                .withValue("someValue")
                .withConfigSourceName("test-source")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)
                .build();

        // Act: retrieve the line number
        int lineNumber = configValue.getLineNumber();

        // Assert: the line number should match the one we set
        assertEquals("The line number should be the one provided during building", 42, lineNumber);
    }
}
