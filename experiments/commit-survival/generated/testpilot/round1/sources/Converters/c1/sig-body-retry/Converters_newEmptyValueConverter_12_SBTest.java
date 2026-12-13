package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_12_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: create the empty‑value converter
        Converter<String> emptyConverter = Converters.newEmptyValueConverter(delegate);

        // Assert: empty input yields null (no delegation)
        assertNull("Empty string should be converted to null", emptyConverter.convert(""));

        // Assert: non‑empty input is delegated to the original converter
        assertEquals("converted", emptyConverter.convert("value"));

        // Verify delegation behaviour
        Mockito.verify(delegate, Mockito.never()).convert("");
        Mockito.verify(delegate).convert("value");

        // Additional contract: passing a null delegate must throw NPE
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
