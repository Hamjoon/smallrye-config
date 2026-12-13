package io.smallrye.config;

import io.smallrye.config.Converters.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class Converters_patternValidatingConverter_26_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // ----- happy path ----------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("abc")).thenReturn("converted");

        Pattern pattern = Pattern.compile("^[a-z]+$");
        Converter<String> validator = Converters.patternValidatingConverter(delegate, pattern);

        // value matches the pattern – delegate should be invoked and result returned
        String result = validator.convert("abc");
        assertEquals("converted", result);
        Mockito.verify(delegate).convert("abc");

        // ----- failure path --------------------------------------------------
        // value does NOT match the pattern – an IllegalArgumentException must be thrown
        try {
            validator.convert("123");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // the message should contain the offending value (implementation detail)
            assertTrue(e.getMessage().contains("123"));
            // the delegate must NOT have been called for the invalid value
            Mockito.verifyNoMoreInteractions(delegate);
        }
    }
}
