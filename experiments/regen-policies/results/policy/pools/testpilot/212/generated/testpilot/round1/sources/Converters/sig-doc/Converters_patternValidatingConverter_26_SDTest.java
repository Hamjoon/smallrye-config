package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_patternValidatingConverter_26_SDTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Pattern digitPattern = Pattern.compile("\\d+");

        // delegate should simply return the supplied value when it is called
        Mockito.when(delegate.convert("123")).thenReturn("123");

        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, digitPattern);

        // Act & Assert – matching value
        String result = validatingConverter.convert("123");
        assertEquals("123", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Act & Assert – non‑matching value
        try {
            validatingConverter.convert("abc");
            fail("Expected an exception because the value does not match the pattern");
        } catch (Exception e) {
            // The implementation uses ConfigMessages.msg.invalidPattern which returns a ConfigException
            // (a subclass of IllegalArgumentException). We only need to ensure an exception is thrown
            // and that its message mentions the offending value and the pattern.
            String msg = e.getMessage();
            assertThat(msg, containsString("abc"));
            assertThat(msg, containsString(digitPattern.pattern()));
        }
    }
}
