package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalDouble;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SBTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // Arrange – create a mock delegate converter for Double values
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = (Converter<Double>) Mockito.mock(Converter.class);

        // Define delegate behaviour
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23);
        Mockito.when(delegate.convert("bad")).thenReturn(null); // simulate a conversion that yields null

        // Act – obtain the OptionalDouble converter
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        // 1. Normal conversion – delegate returns a non‑null Double
        OptionalDouble result = optionalConverter.convert("1.23");
        assertTrue("OptionalDouble should be present for a valid value", result.isPresent());
        assertEquals("Converted value should match the delegate's Double", 1.23, result.getAsDouble(), 0.000001);
        Mockito.verify(delegate).convert("1.23");

        // 2. Null input – should yield OptionalDouble.empty() without invoking the delegate
        OptionalDouble nullInput = optionalConverter.convert(null);
        assertFalse("OptionalDouble should be empty for null input", nullInput.isPresent());
        Mockito.verify(delegate, Mockito.never()).convert(null);

        // 3. Empty string – should also yield OptionalDouble.empty() without invoking the delegate
        OptionalDouble emptyString = optionalConverter.convert("");
        assertFalse("OptionalDouble should be empty for empty string", emptyString.isPresent());
        Mockito.verify(delegate, Mockito.never()).convert("");

        // 4. Delegate returns null – the converter must translate this to OptionalDouble.empty()
        OptionalDouble delegateNull = optionalConverter.convert("bad");
        assertFalse("OptionalDouble should be empty when delegate returns null", delegateNull.isPresent());
        Mockito.verify(delegate).convert("bad");
    }
}
