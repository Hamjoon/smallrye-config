package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import io.smallrye.config.ConfigValueImpl;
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
        // Arrange – create a ConfigValue with known data
        ConfigValue configValue = new ConfigValueImpl(
                "my.prop",          // name
                "myValue",          // value
                "myRawValue",       // raw value
                "mySource",         // source name
                123                 // source ordinal
        );

        // Act – obtain the string representation
        String result = configValue.toString();

        // Assert – the string must contain all supplied fields
        assertThat(result, Matchers.allOf(
                Matchers.containsString("my.prop"),
                Matchers.containsString("myValue"),
                Matchers.containsString("myRawValue"),
                Matchers.containsString("mySource"),
                Matchers.containsString("123")
        ));
    }
}
