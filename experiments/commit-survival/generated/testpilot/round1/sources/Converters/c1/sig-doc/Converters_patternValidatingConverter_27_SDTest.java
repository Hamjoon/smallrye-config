package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#patternValidatingConverter(Converter, String)}.
 */
public class Converters_patternValidatingConverter_27_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- arrange -------------------------------------------------------
        // a mock delegate that simply returns the supplied value upper‑cased
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("abc")).thenReturn("ABC");
        Mockito.when(delegate.convert("xyz")).thenReturn("XYZ");

        // pattern that only accepts strings starting with 'a'
        String pattern = "^a.*$";

        // obtain the wrapping converter
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, pattern);

        // ----- act & assert ---------------------------------------------------
        // 1. value that matches the pattern – delegate should be invoked
        String result = validatingConverter.convert("abc");
        assertThat("The matching value should be delegated and returned", result, is("ABC"));
        Mockito.verify(delegate).convert("abc");

        // 2. value that does NOT match the pattern – an exception must be thrown
        try {
            validatingConverter.convert("xyz");
            fail("Expected an exception because the value does not match the pattern");
        } catch (RuntimeException e) {
            // The exact type is ConfigException (a RuntimeException) – we only assert the message contains the pattern
            String msg = e.getMessage();
            assertThat("Exception message should mention the invalid value", msg, containsString("xyz"));
            assertThat("Exception message should mention the pattern", msg, containsString(pattern));
        }

        // verify that the delegate was NOT called for the non‑matching value
        Mockito.verify(delegate, Mockito.never()).convert("xyz");
    }
}
