package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ConfigValue#toString()} implementation.
 */
public class ConfigValue_toString_26_STest {

    @Test
    public void testToString() {
        // Arrange: create a ConfigValue instance with known data.
        ConfigValue configValue = new ConfigValue(
                "my.prop",          // name
                "123",              // value
                "mySource",         // source name
                100,                // source ordinal
                false,              // isExpression
                false);             // isDefault

        // Act: obtain the string representation.
        String result = configValue.toString();

        // Assert: the string must contain all supplied fields and start with the class name.
        assertThat(result, Matchers.allOf(
                Matchers.startsWith("ConfigValue"),
                Matchers.containsString("my.prop"),
                Matchers.containsString("123"),
                Matchers.containsString("mySource"),
                Matchers.containsString("100")
        ));
    }
}
