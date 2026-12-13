package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalDouble;
import static org.mockito.Mockito.*;

public class Converters_newOptionalDoubleConverter_10_SBTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange: create a mock delegate converter for Double
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = mock(Converter.class);

        // Define behaviour of the delegate
        when(delegate.convert("1.23")).thenReturn(1.23);
        when(delegate.convert("empty")).thenReturn(null);

        // Act: obtain the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // Assert: a present value is correctly wrapped
        OptionalDouble present = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present for a non‑null delegate result", present.isPresent());
        assertEquals(1.23, present.getAsDouble(), 0.000001);

        // Assert: a null delegate result yields an empty OptionalDouble
        OptionalDouble empty = optionalConverter.convert("empty");
        assertFalse("OptionalDouble should be empty when delegate returns null", empty.isPresent());

        // Verify that the delegate was invoked with the exact arguments
        verify(delegate).convert("1.23");
        verify(delegate).convert("empty");
        verifyNoMoreInteractions(delegate);
    }
}
