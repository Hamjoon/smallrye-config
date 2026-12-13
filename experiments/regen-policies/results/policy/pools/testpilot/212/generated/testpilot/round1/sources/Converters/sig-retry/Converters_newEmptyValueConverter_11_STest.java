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
        // Arrange: a mock delegate converter that knows how to convert a non‑empty value
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("foo")).thenReturn("convertedFoo");

        String emptyValue = "EMPTY";

        // Act: create the wrapper converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyValue);

        // Assert: non‑empty input is delegated
        assertEquals("convertedFoo", wrapper.convert("foo"));
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");

        // Assert: null input yields the configured empty value
        assertEquals(emptyValue, wrapper.convert(null));

        // Assert: empty string input yields the configured empty value
        assertEquals(emptyValue, wrapper.convert(""));

        // Verify that the delegate was not invoked for null or empty inputs
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
