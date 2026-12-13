package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_newEmptyValueConverter_12_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the wrapper converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate);

        // 1. Empty string should be treated as empty and result in null without delegating
        String resultEmpty = wrapper.convert("");
        assertNull("Empty input should produce null", resultEmpty);
        // Verify delegate was never called for the empty string
        verify(delegate, never()).convert(anyString());

        // 2. Null input should also be treated as empty and produce null without delegating
        String resultNull = wrapper.convert(null);
        assertNull("Null input should produce null", resultNull);
        // Still no interaction with the delegate
        verify(delegate, never()).convert(anyString());

        // 3. Non‑empty input should be delegated to the underlying converter
        String resultValue = wrapper.convert("value");
        assertEquals("converted", resultValue);
        // Verify delegate was called exactly once with the non‑empty value
        verify(delegate, times(1)).convert("value");
    }
}
