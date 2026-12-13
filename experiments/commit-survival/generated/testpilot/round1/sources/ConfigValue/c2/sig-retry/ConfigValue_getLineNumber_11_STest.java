package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;

public class ConfigValue_getLineNumber_11_STest {

    @Test
    public void testGetLineNumber() {
        // Build a ConfigValue with a known line number
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(123)
                .build();

        // Verify that getLineNumber returns the value we set
        assertEquals("The line number should be the one supplied to the builder", 123, configValue.getLineNumber());
    }
}
