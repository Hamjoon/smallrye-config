package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalLongConverter(Converter)}.
 */
public class Converters_newOptionalLongConverter_9_STest {

    @Test
    public void testNewOptionalLongConverter() {
        // Arrange: create a mock delegate converter for Long values
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);

        // Define behaviour of the delegate
        Mockito.when(delegate.convert("123")).thenReturn(123L);
        Mockito.when(delegate.convert("empty")).thenReturn(null);
        // The delegate should not be called with a null argument; we don't set up any behaviour for it.

        // Act: obtain the OptionalLong converter
        Converter<OptionalLong> optionalLongConverter = Converters.newOptionalLongConverter(delegate);

        // 1. Normal conversion – delegate returns a non‑null Long
        OptionalLong result = optionalLongConverter.convert("123");
        assertTrue("OptionalLong should be present for value \"123\"", result.isPresent());
        assertEquals("OptionalLong value should match delegate conversion", 123L, result.getAsLong());

        // 2. Delegate returns null – should yield OptionalLong.empty()
        OptionalLong emptyResult = optionalLongConverter.convert("empty");
        assertFalse("OptionalLong should be empty when delegate returns null", emptyResult.isPresent());

        // 3. Input string is null – should yield OptionalLong.empty() without invoking delegate
        OptionalLong nullInputResult = optionalLongConverter.convert(null);
        assertFalse("OptionalLong should be empty for null input", nullInputResult.isPresent());
        // Verify that delegate.convert was never called with a null argument
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.isNull());

        // Verify that delegate was called exactly twice with the expected non‑null arguments
        Mockito.verify(delegate, Mockito.times(1)).convert("123");
        Mockito.verify(delegate, Mockito.times(1)).convert("empty");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
