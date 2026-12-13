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

        // Act: wrap the delegate with the empty‑value handling converter
        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);

        // Assert: non‑empty input is delegated unchanged
        String result = emptyValueConverter.convert("value");
        assertEquals("converted", result);
        verify(delegate, times(1)).convert("value");

        // Assert: empty input yields null and does NOT invoke the delegate
        String emptyResult = emptyValueConverter.convert("");
        assertNull(emptyResult);
        verify(delegate, never()).convert("");
    }
}
