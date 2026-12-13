package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.CoreMatchers.containsString;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange: a mock delegate that simply returns the supplied value upper‑cased
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("OK");

        // The pattern only allows digits
        String digitPattern = "\\d+";
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, digitPattern);

        // Act & Assert: a valid value passes through to the delegate
        String result = validatingConverter.convert("123");
        assertEquals("OK", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Act & Assert: an invalid value triggers an IllegalArgumentException
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException for value not matching pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the pattern and the offending value
            String expectedFragment = String.format("pattern \"%s\" does not match value \"abc\"", digitPattern);
            // ConfigMessages may format the message differently; we just check that the pattern appears
            assertThat(e.getMessage(), containsString(digitPattern));
            assertThat(e.getMessage(), containsString("abc"));
        }

        // Verify that the delegate was never called for the invalid value
        Mockito.verify(delegate, Mockito.never()).convert("abc");
    }
}
