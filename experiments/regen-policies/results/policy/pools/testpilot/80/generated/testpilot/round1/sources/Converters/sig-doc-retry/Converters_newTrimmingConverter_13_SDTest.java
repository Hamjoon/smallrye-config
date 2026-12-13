package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newTrimmingConverter_13_SDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the trimming converter
        Converter<String> trimming = Converters.newTrimmingConverter(delegate);

        // Assert: normal trimming – leading/trailing whitespace should be removed before delegation
        String result = trimming.convert("  value  ");
        assertEquals("converted", result);
        Mockito.verify(delegate).convert("value");

        // Reset mock to verify null handling separately
        Mockito.reset(delegate);

        // Assert: null input should return null and must not invoke the delegate
        String nullResult = trimming.convert(null);
        assertNull(nullResult);
        Mockito.verifyZeroInteractions(delegate);
    }
}
