package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigValue#getLineNumber()}.
 */
public class ConfigValue_getLineNumber_11_SBTest {

    @Test
    public void testGetLineNumber() {
        // Build a ConfigValue with a known line number
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(100)
                .withLineNumber(42)
                .build();

        // Verify that the line number is returned correctly
        assertEquals("The line number should be the one supplied to the builder", 42, configValue.getLineNumber());
    }
}
