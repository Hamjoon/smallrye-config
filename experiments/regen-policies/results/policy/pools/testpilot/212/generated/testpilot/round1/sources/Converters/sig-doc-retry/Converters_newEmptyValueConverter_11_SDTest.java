package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_newEmptyValueConverter_11_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange – a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        when(delegate.convert("value")).thenReturn("converted");

        String emptyValue = "EMPTY";

        // Act – create the empty‑value converter
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);

        // Assert – null input yields the empty value and does not delegate
        assertEquals("Empty value should be returned for null input", emptyValue, converter.convert(null));
        verify(delegate, never()).convert(null);

        // Assert – empty string input yields the empty value and does not delegate
        assertEquals("Empty value should be returned for empty string input", emptyValue, converter.convert(""));
        verify(delegate, never()).convert("");

        // Assert – non‑empty input is delegated to the original converter
        assertEquals("Delegate should be used for non‑empty input", "converted", converter.convert("value"));
        verify(delegate, times(1)).convert("value");

        // Additional check – passing a null delegate must fail fast
        try {
            Converters.newEmptyValueConverter(null, emptyValue);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException | IllegalArgumentException e) {
            // Expected – the exact exception type is implementation dependent,
            // we only care that an exception is thrown.
        }
    }
}
