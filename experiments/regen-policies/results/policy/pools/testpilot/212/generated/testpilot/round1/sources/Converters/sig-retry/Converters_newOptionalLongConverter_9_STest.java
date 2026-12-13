package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newOptionalLongConverter_9_STest {

    @Test
    public void testNewOptionalLongConverter() {
        // Create a mock delegate converter for Long values
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);

        // Normal conversion: delegate returns a non‑null Long
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        // Null conversion: delegate returns null (should become OptionalLong.empty())
        Mockito.when(delegate.convert("empty")).thenReturn(null);
        // Exception propagation: delegate throws an exception
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("bad"));

        // Obtain the OptionalLong converter from Converters
        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);

        // 1. Verify that a normal value is wrapped correctly
        OptionalLong result = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present for non‑null delegate value", result.isPresent());
        assertEquals("Wrapped value should match delegate value", 123L, result.getAsLong());

        // 2. Verify that a null delegate value yields an empty OptionalLong
        OptionalLong emptyResult = optionalConverter.convert("empty");
        assertFalse("OptionalLong should be empty when delegate returns null", emptyResult.isPresent());

        // 3. Verify that exceptions from the delegate are propagated unchanged
        try {
            optionalConverter.convert("bad");
            fail("Expected IllegalArgumentException to be propagated from delegate");
        } catch (IllegalArgumentException e) {
            assertEquals("bad", e.getMessage());
        }
    }
}
