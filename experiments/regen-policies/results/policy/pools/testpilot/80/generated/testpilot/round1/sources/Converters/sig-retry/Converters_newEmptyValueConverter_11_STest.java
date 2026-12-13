package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_STest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate converter that simply returns the supplied value unchanged
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("hello")).thenReturn("hello");

        String emptyValue = "default";

        // Act: create the wrapper converter
        Converter<String> converter = Converters.newEmptyValueConverter(delegate, emptyValue);

        // Assert: non‑empty input is delegated
        assertEquals("hello", converter.convert("hello"));
        // Assert: empty string yields the configured empty value
        assertEquals(emptyValue, converter.convert(""));
        // Assert: null input also yields the configured empty value
        assertEquals(emptyValue, converter.convert(null));

        // Verify that the delegate was only invoked for the non‑empty value
        Mockito.verify(delegate).convert("hello");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
