package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.OptionalLong;

import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newOptionalLongConverter_9_SBTest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange – create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = mock(Converter.class);

        // Define behaviour for two different inputs
        when(delegate.convert("123")).thenReturn(123L);
        when(delegate.convert("empty")).thenReturn(null);

        // Act – obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // Convert a non‑empty value
        OptionalLong present = optionalLongConverter.convert("123");
        assertTrue("Expected OptionalLong to be present for value \"123\"", present.isPresent());
        assertEquals("Expected the converted long value to match the delegate's result", 123L, present.getAsLong());

        // Convert an empty value (delegate returns null)
        OptionalLong absent = optionalLongConverter.convert("empty");
        assertFalse("Expected OptionalLong to be empty when delegate returns null", absent.isPresent());

        // Verify that the delegate was invoked with the exact arguments we supplied
        verify(delegate).convert("123");
        verify(delegate).convert("empty");
        verifyNoMoreInteractions(delegate);
    }
}
