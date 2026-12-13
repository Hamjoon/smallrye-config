package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_patternValidatingConverter_27_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // A simple delegate that just returns the supplied string (identity converter)
        Converter<String> delegate = new Converter<String>() {
            @Override
            public String convert(String value) {
                return value;
            }
        };

        // Create a pattern‑validating converter that only accepts strings consisting of digits
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, "\\d+");

        // Positive case – the value matches the pattern
        String good = "123456";
        assertEquals(good, validatingConverter.convert(good));

        // Negative case – the value does not match the pattern, expect a ConfigException
        String bad = "12a34";
        try {
            validatingConverter.convert(bad);
            fail("Expected a ConfigException because the value does not match the pattern");
        } catch (RuntimeException e) {
            // SmallRye Config throws a ConfigException (which extends RuntimeException)
            // Verify that the exception originates from ConfigMessages.msg.invalidPattern(...)
            String expectedMessageFragment = "invalid pattern";
            assertTrue("Exception message should mention invalid pattern",
                    e.getMessage().toLowerCase().contains(expectedMessageFragment));
        }
    }
}
