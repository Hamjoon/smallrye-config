package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_12_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange – a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act – create the empty‑value wrapper
        Converter<String> emptyConverter = Converters.newEmptyValueConverter(delegate);

        // Assert – empty input yields null and never delegates
        assertNull("Empty string should be converted to null", emptyConverter.convert(""));
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.anyString());

        // Assert – non‑empty input is delegated unchanged
        String result = emptyConverter.convert("value");
        assertEquals("converted", result);
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
    }
}
