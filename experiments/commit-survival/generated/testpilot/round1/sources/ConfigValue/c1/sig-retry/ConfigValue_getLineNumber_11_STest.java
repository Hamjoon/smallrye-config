package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLineNumber_11_STest {

    @Test
    public void testGetLineNumber() {
        // Build a ConfigValue with an explicit line number
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("someValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(123)
                .build();

        // Verify that getLineNumber() returns the value supplied to the builder
        assertEquals("The line number should be the one set via the builder", 123, configValue.getLineNumber());
    }
}
