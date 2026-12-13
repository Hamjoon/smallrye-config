package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_patternValidatingConverter_27_SBDTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange: a mock delegate that simply returns the integer value of the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act: create a pattern‑validating converter that only accepts digits
        Converter<Integer> validatingConverter = Converters.patternValidatingConverter(delegate, "\\d+");

        // Assert: a matching value is delegated and returned correctly
        assertEquals(Integer.valueOf(123), validatingConverter.convert("123"));
        Mockito.verify(delegate).convert("123");

        // Assert: a non‑matching value causes an IllegalArgumentException with an appropriate message
        try {
            validatingConverter.convert("abc");
            fail("Expected IllegalArgumentException because the value does not match the pattern");
        } catch (IllegalArgumentException e) {
            // The message should contain the pattern and the offending value (implementation uses ConfigMessages)
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("\\d+"),
                    Matchers.containsString("abc")
            ));
        }
    }
}
