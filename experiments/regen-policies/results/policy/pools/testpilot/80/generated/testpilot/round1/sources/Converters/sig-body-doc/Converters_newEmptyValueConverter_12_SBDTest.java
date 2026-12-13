package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate converter that only knows how to convert "value"
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: wrap the delegate with the empty‑value handling converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate);

        // Assert: null input yields null without delegating
        assertNull("Converter should return null for null input", wrapper.convert(null));
        // Assert: empty string yields null without delegating
        assertNull("Converter should return null for empty string", wrapper.convert(""));
        // Assert: non‑empty input is delegated and the result is returned
        assertEquals("converted", wrapper.convert("value"));
        // Verify delegation happened exactly once for the non‑empty value
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        // Verify no delegation for null or empty inputs
        Mockito.verify(delegate, Mockito.never()).convert(null);
        Mockito.verify(delegate, Mockito.never()).convert("");

        // Additional contract check: passing a null delegate must throw NPE
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception
        }
    }
}
