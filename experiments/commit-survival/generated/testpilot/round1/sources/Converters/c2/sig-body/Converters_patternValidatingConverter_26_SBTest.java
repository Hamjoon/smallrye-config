package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.regex.Pattern;

import static org.junit.Assert.*;

public class Converters_patternValidatingConverter_26_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("123");

        Pattern digitPattern = Pattern.compile("\\d+");
        Converter<String> validator = Converters.patternValidatingConverter(delegate, digitPattern);

        // Act & Assert – matching value
        String result = validator.convert("123");
        assertEquals("123", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Act & Assert – non‑matching value should throw IllegalArgumentException
        try {
            validator.convert("abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            // Verify the message comes from ConfigMessages (optional, but ensures correct source)
            assertTrue(e.getMessage().contains(ConfigMessages.msgPatternInvalid(digitPattern).get()));
        }

        // The delegate must not be invoked for the invalid value
        Mockito.verify(delegate, Mockito.times(0)).convert("abc");
    }
}
