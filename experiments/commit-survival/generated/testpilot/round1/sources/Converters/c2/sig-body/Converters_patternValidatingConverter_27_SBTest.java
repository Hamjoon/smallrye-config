package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_patternValidatingConverter_27_SBTest {

    @Test
    public void testPatternValidatingConverter() {
        // Arrange: a mock delegate that converts a valid numeric string to an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act: create a pattern‑validating converter that only accepts digits
        Converter<Integer> converter = Converters.patternValidatingConverter(delegate, "\\d+");

        // Assert: a matching value is delegated and the result is returned
        Integer result = converter.convert("123");
        assertEquals(Integer.valueOf(123), result);
        Mockito.verify(delegate).convert("123");

        // Assert: a non‑matching value causes an IllegalArgumentException
        try {
            converter.convert("abc");
            fail("Expected IllegalArgumentException for non‑matching input");
        } catch (IllegalArgumentException e) {
            // The message should contain the pattern that was violated
            assertThat(e.getMessage(), Matchers.containsString("\\d+"));
        }
    }
}
