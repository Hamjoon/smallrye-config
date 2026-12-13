package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalDouble;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalDoubleConverter(Converter)}.
 */
public class Converters_newOptionalDoubleConverter_10_SBDTest {

    @Test
    public void testNewOptionalDoubleConverter() {
        // ----- happy path: delegate returns a non‑null Double -----
        @SuppressWarnings("unchecked")
        Converter<Double> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("1.23")).thenReturn(1.23d);
        Converter<OptionalDouble> optConverter = Converters.newOptionalDoubleConverter(delegate);

        OptionalDouble result = optConverter.convert("1.23");
        assertTrue("Result should be present", result.isPresent());
        assertEquals("Result value must match delegate conversion", 1.23d, result.getAsDouble(), 0.000001);

        // ----- delegate returns null -> OptionalDouble.empty() -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalDouble emptyResult = optConverter.convert("null");
        assertFalse("Result should be empty when delegate returns null", emptyResult.isPresent());

        // ----- null delegate should cause NPE -----
        try {
            Converters.newOptionalDoubleConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception – message is optional
        }
    }
}
