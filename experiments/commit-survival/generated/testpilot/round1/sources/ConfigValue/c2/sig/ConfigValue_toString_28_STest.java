package io.smallrye.config;

import io.smallrye.config.ConfigValue;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class ConfigValue_toString_28_STest {

    @Test
    public void testToString() {
        // Build a ConfigValue with known properties
        ConfigValue configValue = ConfigValue.builder()
                .withName("my.prop")
                .withValue("myValue")
                .withConfigSourceName("mySource")
                .withConfigSourceOrdinal(200)
                .build();

        // Obtain the string representation
        String result = configValue.toString();

        // Basic sanity checks
        assertNotNull("toString() should not return null", result);
        assertThat("toString() should contain the property name",
                result, Matchers.containsString("my.prop"));
        assertThat("toString() should contain the property value",
                result, Matchers.containsString("myValue"));
        assertThat("toString() should contain the config source name",
                result, Matchers.containsString("mySource"));
        assertThat("toString() should contain the config source ordinal",
                result, Matchers.containsString("200"));
    }
}
