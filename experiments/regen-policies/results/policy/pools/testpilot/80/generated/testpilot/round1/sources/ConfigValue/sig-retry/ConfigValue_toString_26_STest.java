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
        // Arrange: create a ConfigValue instance with known data using the builder.
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("123")             // value
                .withSourceName("mySource")   // source name
                .withSourceOrdinal(100)       // source ordinal
                .withExpression(false)        // isExpression
                .withDefault(false)           // isDefault
                .build();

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
