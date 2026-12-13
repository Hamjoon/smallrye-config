package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ConfigValue#toString()} implementation.
 */
public class ConfigValue_toString_28_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a ConfigValue with known data
        String name = "my.test.property";
        String value = "someValue";
        int ordinal = 250;
        String sourceName = "my-source";

        // ConfigValue must be built via its builder, not via a public constructor
        ConfigValue configValue = ConfigValue.builder()
                .withName(name)
                .withValue(value)
                .withOrdinal(ordinal)
                .withSourceName(sourceName)
                .build();

        // Act – obtain the string representation
        String result = configValue.toString();

        // Assert – the result must be non‑null and contain all supplied fields
        assertNotNull("toString() must not return null", result);
        assertThat(result, Matchers.allOf(
                Matchers.containsString(name),
                Matchers.containsString(value),
                Matchers.containsString(sourceName),
                Matchers.containsString(Integer.toString(ordinal))
        ));
    }
}
