package io.smallrye.config;

import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converters.Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // A simple delegate converter that returns the raw string unchanged.
        Converter<String> delegate = value -> value;

        // Pattern that only accepts values starting with "foo".
        String pattern = "^foo.*$";

        // Obtain the validating converter.
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, pattern);

        // ---- Positive case: value matches the pattern ----
        String matchingValue = "foobar";
        assertEquals("The converter should return the original value when it matches the pattern",
                matchingValue, validatingConverter.convert(matchingValue));

        // ---- Negative case: value does NOT match the pattern ----
        String nonMatchingValue = "barbaz";
        try {
            validatingConverter.convert(nonMatchingValue);
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The exception message should contain the pattern that was violated.
            assertThat(e.getMessage(), Matchers.containsString(pattern));
        }
    }
}
