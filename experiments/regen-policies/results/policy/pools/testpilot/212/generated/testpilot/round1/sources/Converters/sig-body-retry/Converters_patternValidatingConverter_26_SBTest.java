package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.regex.Pattern;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_patternValidatingConverter_26_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange – a simple pattern and a mock delegate converter
        Pattern datePattern = Pattern.compile("\\d{4}-\\d{2}-\\d{2}");
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("2023-01-01")).thenReturn("valid-date");

        // Act – create the validating converter
        Converter<String> validatingConverter = Converters.patternValidatingConverter(delegate, datePattern);

        // 1. Matching input should be delegated and the result returned
        String result = validatingConverter.convert("2023-01-01");
        assertEquals("valid-date", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("2023-01-01");

        // 2. Non‑matching input should cause an IllegalArgumentException with the correct message
        try {
            validatingConverter.convert("not-a-date");
            fail("Expected IllegalArgumentException for input not matching the pattern");
        } catch (IllegalArgumentException e) {
            String expectedMessage = ConfigMessages.msg.patternInvalid(datePattern);
            assertThat(e.getMessage(), is(expectedMessage));
        }

        // Verify that the delegate was never called for the invalid input
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
