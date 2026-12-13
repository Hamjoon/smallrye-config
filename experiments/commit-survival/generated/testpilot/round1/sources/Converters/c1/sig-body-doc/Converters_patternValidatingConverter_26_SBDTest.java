package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.regex.Pattern;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, Pattern)}.
 */
public class Converters_patternValidatingConverter_26_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("abc")).thenReturn("converted");

        // pattern that accepts only lower‑case letters
        Pattern pattern = Pattern.compile("[a-z]+");

        // the converter under test
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);

        // ----- act & assert – matching value ---------------------------------
        String ok = validator.convert("abc");
        assertEquals("converted", ok);
        // delegate must have been invoked exactly once with the matching value
        Mockito.verify(delegate, Mockito.times(1)).convert("abc");

        // ----- act & assert – non‑matching value -----------------------------
        try {
            validator.convert("123");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // the message should contain the offending value (implementation detail)
            assertThat(e.getMessage(), Matchers.containsString("123"));
        }

        // delegate must NOT have been called for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert("123");
        // no other unexpected interactions
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
