package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.regex.Pattern;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_patternValidatingConverter_26_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // a simple delegate that just returns the supplied string
        Converter<String> delegate = value -> value;

        // pattern that accepts only digits
        Pattern digitPattern = Pattern.compile("\\d+");

        // obtain the wrapper converter
        Converter<String> wrapper = Converters.patternValidatingConverter(delegate, digitPattern);

        // --- happy path: value matches the pattern ---
        String matching = "12345";
        assertEquals("The wrapper should return the delegate result for matching input",
                matching, wrapper.convert(matching));

        // --- failure path: value does NOT match the pattern ---
        String nonMatching = "abc123";
        try {
            wrapper.convert(nonMatching);
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // the message must be the one produced by ConfigMessages
            String expectedMessage = ConfigMessages.msg.patternInvalid(nonMatching, digitPattern);
            assertThat("Exception message should be produced by ConfigMessages",
                    e.getMessage(), Matchers.equalTo(expectedMessage));
        }

        // --- null arguments should cause NPEs (optional sanity check) ---
        try {
            Converters.patternValidatingConverter(null, digitPattern);
            fail("Expected NullPointerException for null delegate");
        } catch (NullPointerException ignored) {
        }

        try {
            Converters.patternValidatingConverter(delegate, null);
            fail("Expected NullPointerException for null pattern");
        } catch (NullPointerException ignored) {
        }
    }
}
