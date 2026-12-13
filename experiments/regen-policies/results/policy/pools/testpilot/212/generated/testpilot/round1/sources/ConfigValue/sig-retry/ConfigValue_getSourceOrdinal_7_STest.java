package io.smallrye.config;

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

        // ConfigValue instances are created via its builder.
        ConfigValue configValue = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withSourceOrdinal(expectedOrdinal)
                .withSourceName(sourceName)
                .build();

        // Act – retrieve the source ordinal
        int actualOrdinal = configValue.getSourceOrdinal();

        // Assert – the returned ordinal must be the one supplied at construction time
        assertEquals(
                "The source ordinal returned by ConfigValue#getSourceOrdinal() must match the value supplied to the builder.",
                expectedOrdinal,
                actualOrdinal);
    }
}
