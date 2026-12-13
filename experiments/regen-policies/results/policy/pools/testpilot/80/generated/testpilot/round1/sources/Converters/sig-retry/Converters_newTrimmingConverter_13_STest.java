package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_STest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // The delegate will return an upper‑cased version of the trimmed input
        Mockito.when(delegate.convert("hello")).thenReturn("HELLO");

        // Act: obtain the trimming converter
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);

        // 1. Verify that leading/trailing whitespace is removed before delegation
        String trimmedResult = trimmingConverter.convert("  hello  ");
        assertEquals("HELLO", trimmedResult);
        // The delegate must have been called with the trimmed value only
        Mockito.verify(delegate).convert("hello");

        // 2. Verify null handling – the trimming converter should return null
        //    and must not invoke the delegate for a null input.
        Mockito.reset(delegate);
        String nullResult = trimmingConverter.convert(null);
        assertNull(nullResult);
        Mockito.verifyNoInteractions(delegate);
    }
}
