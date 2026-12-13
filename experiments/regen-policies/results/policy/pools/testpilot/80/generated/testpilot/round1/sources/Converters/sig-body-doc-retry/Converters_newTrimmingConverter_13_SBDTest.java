package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newTrimmingConverter_13_SBDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter that simply returns the received string
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("value")).thenReturn("value");
        when(delegate.convert(null)).thenReturn(null);

        // Act: obtain the trimming converter and invoke it with a padded string
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  value  ");

        // Assert: the delegate should have been called with the trimmed value
        verify(delegate, times(1)).convert("value");
        assertEquals("value", result);

        // Additional sanity check: null input should be passed through unchanged
        String nullResult = trimmingConverter.convert(null);
        verify(delegate, times(1)).convert(null);
        assertNull(nullResult);
    }
}
