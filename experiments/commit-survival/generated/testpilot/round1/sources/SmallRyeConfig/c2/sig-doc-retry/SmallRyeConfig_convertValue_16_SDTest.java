package io.smallrye.config;

import io.smallrye.config.SmallRyeConfig;
import io.smallrye.config.SmallRyeConfigBuilder;
import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class SmallRyeConfig_convertValue_16_SDTest {

    @Test
    public void testConvertValue() {
        // Build a minimal SmallRyeConfig instance – no sources are required for convertValue()
        SmallRyeConfig config = new SmallRyeConfigBuilder().build();

        // --------------------------------------------------------------------
        // 1) Successful conversion of a valid integer value
        // --------------------------------------------------------------------
        ConfigValue valid = new ConfigValue(
                "my.int",          // name
                "42",              // value
                "test-source",    // source name
                100,               // source ordinal
                null);             // ConfigSource (not needed for this test)

        // Use a simple lambda‑based converter; SmallRye also provides a built‑in one,
        // but the lambda keeps the test independent of internal helper methods.
        Converter<Integer> intConverter = value -> Integer.valueOf(value);
        Integer result = config.convertValue(valid, intConverter);
        assertThat("Converted value should be 42", result, is(42));

        // --------------------------------------------------------------------
        // 2) Conversion failure – the underlying converter throws IllegalArgumentException
        // --------------------------------------------------------------------
        ConfigValue invalid = new ConfigValue(
                "my.int",          // name
                "not-a-number",   // value that cannot be parsed as Integer
                "test-source",
                100,
                null);

        try {
            config.convertValue(invalid, intConverter);
            fail("Expected IllegalArgumentException when converting an invalid integer string");
        } catch (IllegalArgumentException e) {
            // expected – verify the message contains the property name for better diagnostics
            assertThat(e.getMessage(), containsString("my.int"));
        }
    }
}
