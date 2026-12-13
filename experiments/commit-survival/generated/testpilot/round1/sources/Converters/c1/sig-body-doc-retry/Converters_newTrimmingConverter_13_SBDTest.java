package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newTrimmingConverter_13_SBDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        // Define behaviour of the delegate: when it receives the trimmed value, return a fixed result
        when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the trimming converter and invoke it with a string that contains surrounding whitespace
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  value  ");

        // Assert: the result should be the delegate's result
        assertEquals("converted", result);
        // Verify that the delegate was called with the trimmed string, not the original one
        verify(delegate, times(1)).convert("value");
        verifyNoMoreInteractions(delegate);

        // Additional check: passing null should return null and must not invoke the delegate
        String nullResult = trimmingConverter.convert(null);
        assertNull(nullResult);
        // No further interactions with the delegate after the null case
        verifyNoMoreInteractions(delegate);
    }
}
