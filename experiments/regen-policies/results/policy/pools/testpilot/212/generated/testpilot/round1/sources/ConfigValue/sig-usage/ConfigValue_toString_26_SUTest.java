package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ConfigValue#toString()} implementation.
 */
public class ConfigValue_toString_26_SUTest {

    @Test
    public void testToString() {
        // Create a ConfigValue with known data.
        ConfigValue configValue = new ConfigValue(
                "my.prop",          // name
                "123",              // value
                "${my.prop}",       // raw value (expression)
                "system-properties", // source name
                400                 // source ordinal
        );

        // Obtain the string representation.
        String result = configValue.toString();

        // Basic sanity checks.
        assertNotNull("toString() must not return null", result);
        assertThat("toString() must contain the property name",
                result, Matchers.containsString("my.prop"));
        assertThat("toString() must contain the resolved value",
                result, Matchers.containsString("123"));
        assertThat("toString() must contain the raw value / expression",
                result, Matchers.containsString("${my.prop}"));
        assertThat("toString() must contain the source name",
                result, Matchers.containsString("system-properties"));
        assertThat("toString() must contain the source ordinal",
                result, Matchers.containsString("400"));
    }
}
