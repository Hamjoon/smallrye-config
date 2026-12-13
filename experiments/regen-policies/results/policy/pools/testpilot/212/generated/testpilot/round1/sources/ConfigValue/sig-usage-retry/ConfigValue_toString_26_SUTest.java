package io.smallrye.config;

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
        // Build a ConfigValue with known data using the builder API.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")          // property name
                .withValue("123")              // resolved value
                .withRawValue("${my.prop}")    // raw value / expression
                .withSourceName("system-properties") // source name
                .withSourceOrdinal(400)        // source ordinal
                .build();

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
