package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_toString_28_SBTest {

    @Test
    public void testToString() {
        // Arrange – create a ConfigValue with known data
        String name = "my.prop";
        String value = "12345";
        String rawValue = "12345";
        String profile = "dev";
        String sourceName = "my-source";
        int sourceOrdinal = 250;
        int sourcePosition = 1;
        int lineNumber = 42;

        ConfigValue configValue = new ConfigValue(
                name,
                value,
                rawValue,
                profile,
                sourceName,
                sourceOrdinal,
                sourcePosition,
                lineNumber
        );

        // Act – obtain the string representation
        String result = configValue.toString();

        // Assert – the format must contain all fields in the expected order
        String expectedPrefix = "ConfigValue{";
        assertTrue("Result should start with the class name and opening brace", result.startsWith(expectedPrefix));
        assertThat(result, allOf(
                containsString("name='" + name + "'"),
                containsString(", value='" + value + "'"),
                containsString(", rawValue='" + rawValue + "'"),
                containsString(", profile='" + profile + "'"),
                containsString(", configSourceName='" + sourceName + "'"),
                containsString(", configSourceOrdinal=" + sourceOrdinal),
                containsString(", configSourcePosition=" + sourcePosition),
                containsString(", lineNumber=" + lineNumber),
                endsWith("}"))
        );
    }
}
