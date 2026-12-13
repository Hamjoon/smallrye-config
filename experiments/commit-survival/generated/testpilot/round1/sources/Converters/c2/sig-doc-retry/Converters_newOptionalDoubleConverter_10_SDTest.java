package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalDouble;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- happy path: delegate returns a non‑null Double -----
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42.0);
        Converter<OptionalDouble> optionalConverter = Converters.newOptionalDoubleConverter(delegate);

        OptionalDouble result = optionalConverter.convert("42");
        assertTrue("OptionalDouble should be present when delegate returns a value", result.isPresent());
        assertEquals("OptionalDouble value must match delegate's Double", 42.0, result.getAsDouble(), 0.0);

        // ----- delegate returns null -> OptionalDouble.empty() -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalDouble emptyResult = optionalConverter.convert("null");
        assertFalse("OptionalDouble should be empty when delegate returns null", emptyResult.isPresent());

        // ----- null delegate should cause NPE with the expected message -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // The ConfigMessages class defines the exact message; we just ensure a message is present.
            assertNotNull("Exception message must not be null", e.getMessage());
        }
    }
}
