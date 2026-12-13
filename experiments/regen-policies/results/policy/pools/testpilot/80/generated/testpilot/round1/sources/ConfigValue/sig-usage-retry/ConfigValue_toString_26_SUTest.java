package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests the {@link ConfigValue#toString()} implementation.
 */
public class ConfigValue_toString_26_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a ConfigValue with known data using the builder
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withRawValue("myRawValue")
                .withSourceName("mySource")
                .withSourceOrdinal(123)
                .build();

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
