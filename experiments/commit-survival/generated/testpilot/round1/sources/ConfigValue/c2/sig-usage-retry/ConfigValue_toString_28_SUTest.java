package io.smallrye.config;

import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class ConfigValue_toString_28_SUTest {

    @Test
    public void testToString() {
        // Arrange – create a ConfigValue with known data using the builder API
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")          // name
                .withValue("123")             // value
                .withRawValue("raw-123")      // rawValue
                .withSourceName("mySource")   // sourceName
                .withSourceOrdinal(200)      // sourceOrdinal
                .build();

        // Act – obtain the string representation
        String result = configValue.toString();

        // Assert – the result should not be null or empty
        assertNotNull("toString() must not return null", result);
        assertFalse("toString() must not return an empty string", result.isEmpty());

        // The string should contain all fields in a readable format
        assertThat(result, allOf(
                containsString("name='my.prop'"),
                containsString("value='123'"),
                containsString("rawValue='raw-123'"),
                containsString("sourceName='mySource'"),
                containsString("sourceOrdinal=200")
        ));

        // Additionally, verify that the string starts with the class name
        assertThat(result, startsWith("ConfigValue"));
    }
}
