package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newTrimmingConverter_13_SBTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: wrap the delegate with the trimming converter
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);

        // 1. Verify that leading/trailing whitespace is trimmed before delegation
        String result = trimmingConverter.convert("  value  ");
        assertEquals("converted", result);
        Mockito.verify(delegate).convert("value");

        // 2. Verify that a null input yields null and does not delegate
        assertNull(trimmingConverter.convert(null));
        Mockito.verifyNoMoreInteractions(delegate);

        // 3. Verify that an already‑trimmed value is passed through unchanged
        result = trimmingConverter.convert("value");
        assertEquals("converted", result);
        // The delegate should now have been called a second time with the same trimmed value
        Mockito.verify(delegate, Mockito.times(2)).convert("value");
    }
}
