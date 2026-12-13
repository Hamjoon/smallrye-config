package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;

import static org.junit.Assert.assertEquals;

/**
 * Tests for {@link ConfigValue#getSourceOrdinal()}.
 */
public class ConfigValue_getSourceOrdinal_7_STest {

    @Test
    public void testGetSourceOrdinal() {
        // Arrange – create a ConfigValue with a known source ordinal
        String name = "my.test.property";
        String value = "someValue";
        int expectedOrdinal = 450;               // any positive integer is fine
        String sourceName = "myTestSource";

        // The public constructor of ConfigValue takes (name, value, sourceOrdinal, sourceName)
        ConfigValue configValue = new ConfigValue(name, value, expectedOrdinal, sourceName);

        // Act – retrieve the source ordinal
        int actualOrdinal = configValue.getSourceOrdinal();

        // Assert – the returned ordinal must be the one supplied at construction time
        assertEquals("The source ordinal returned by ConfigValue#getSourceOrdinal() " +
                     "must match the value supplied to the constructor.", expectedOrdinal, actualOrdinal);
    }
}
