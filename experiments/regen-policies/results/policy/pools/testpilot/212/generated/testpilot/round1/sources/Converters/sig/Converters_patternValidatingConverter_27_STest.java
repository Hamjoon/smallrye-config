package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_patternValidatingConverter_27_STest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange: a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn("ok");

        String pattern = "\\d+";

        // Act: create the validating converter
        Converter<String> converter = Converters.patternValidatingConverter(delegate, pattern);

        // Assert: a matching value is delegated and returned
        String result = converter.convert("123");
        assertEquals("ok", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Assert: a non‑matching value causes an IllegalArgumentException
        try {
            converter.convert("abc");
            fail("Expected IllegalArgumentException for value not matching the pattern");
        } catch (IllegalArgumentException e) {
            // The exception message should contain both the offending value and the pattern
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("abc"),
                    Matchers.containsString(pattern)));
        }

        // Verify that the delegate was never invoked for the invalid value
        Mockito.verify(delegate, Mockito.times(0)).convert("abc");
    }
}
