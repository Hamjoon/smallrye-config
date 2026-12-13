package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // A simple identity delegate converter
        Converter<String> delegate = s -> s;

        // Create a pattern‑validating converter that only accepts strings of digits
        Converter<String> validating = Converters.patternValidatingConverter(delegate, "\\d+");

        // ---- Positive case: value matches the pattern ----
        String matchingInput = "12345";
        assertEquals("The delegate should be invoked and return the original value",
                matchingInput, validating.convert(matchingInput));

        // ---- Negative case: value does NOT match the pattern ----
        String nonMatchingInput = "abc123";
        try {
            validating.convert(nonMatchingInput);
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions both the offending value and the pattern
            assertThat(e.getMessage(), Matchers.containsString(nonMatchingInput));
            assertThat(e.getMessage(), Matchers.containsString("\\d+"));
        }
    }
}
