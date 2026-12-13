package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newTrimmingConverter_13_SBTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        // Define the delegate's behavior for a trimmed value
        when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the trimming converter and invoke it with surrounding whitespace
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  value  ");

        // Assert: the delegate should have been called with the trimmed string
        verify(delegate, times(1)).convert("value");
        // The result should be exactly what the delegate returned
        assertEquals("converted", result);
    }
}
