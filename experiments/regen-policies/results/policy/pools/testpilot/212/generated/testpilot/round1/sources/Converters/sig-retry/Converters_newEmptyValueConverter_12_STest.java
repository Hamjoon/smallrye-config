package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newEmptyValueConverter_12_STest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("value")).thenReturn("converted");

        // Act: wrap the delegate with the empty‑value converter
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);

        // 1. Non‑empty input should be delegated
        String result = emptyValueConverter.convert("value");
        assertEquals("converted", result);
        verify(delegate, times(1)).convert("value");

        // 2. Empty string should yield null without delegating
        String emptyResult = emptyValueConverter.convert("");
        assertNull(emptyResult);
        // No additional interaction for the empty string
        verifyNoMoreInteractions(delegate);

        // 3. Null input should also yield null without delegating
        String nullResult = emptyValueConverter.convert(null);
        assertNull(nullResult);
        // Still no further interactions
        verifyNoMoreInteractions(delegate);
    }
}
