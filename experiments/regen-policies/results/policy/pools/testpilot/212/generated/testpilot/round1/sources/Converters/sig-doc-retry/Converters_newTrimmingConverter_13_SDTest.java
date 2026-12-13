package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newTrimmingConverter_13_SDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("value")).thenReturn("converted");
        when(delegate.convert(null)).thenReturn(null);

        // Act: obtain the trimming converter and invoke it
        Converter<String> trimming = Converters.newTrimmingConverter(delegate);
        String trimmedResult = trimming.convert("  value  ");

        // Assert: the delegate should have received the trimmed string and the result should be forwarded
        assertEquals("converted", trimmedResult);
        verify(delegate).convert("value");

        // Additional check: null input should be passed through unchanged
        assertNull(trimming.convert(null));
        verify(delegate).convert(null);
    }
}
