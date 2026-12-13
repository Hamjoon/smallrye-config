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
        // Arrange – build a ConfigValue with a known line number
        int expectedLineNumber = 57;

        ConfigValue configValue = ConfigValue.builder()
                .withName("test.key")
                .withValue("testValue")
                .withConfigSourceName("testSource")
                .withConfigSourceOrdinal(200)
                .withLineNumber(expectedLineNumber)
                .build();

        // Act – retrieve the line number from the ConfigValue
        int actualLineNumber = configValue.getLineNumber();

        // Assert – the retrieved line number must be the one we set
        assertEquals(
                "The line number returned by ConfigValue#getLineNumber() should match the value supplied to the builder",
                expectedLineNumber,
                actualLineNumber);
    }
}
