package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.regex.Pattern;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, Pattern)}.
 */
public class Converters_patternValidatingConverter_26_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // a simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // pattern that accepts only one or more digits
        Pattern digitPattern = Pattern.compile("\\d+");

        // obtain the validating converter
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, digitPattern);

        // ---- happy path: value matches the pattern ----
        String goodValue = "12345";
        Integer expected = 12345;
        assertEquals("The converter should return the delegate result for matching values",
                expected, validatingConverter.convert(goodValue));

        // ---- error path: value does NOT match the pattern ----
        String badValue = "abc123";

        try {
            validatingConverter.convert(badValue);
            fail("Expected an IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // the message should contain the offending value and the pattern
            String msg = e.getMessage();
            assertThat(msg, Matchers.allOf(
                    Matchers.containsString(badValue),
                    Matchers.containsString(digitPattern.pattern())
            ));
        }
    }
}
