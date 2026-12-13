package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Mock a delegate converter that simply returns the Integer parsed from the String.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("2")).thenReturn(2);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);

        // Create a range converter: [3,10)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 3, true, 10, false);

        // ---- Successful conversions -------------------------------------------------
        // Lower bound (inclusive)
        assertEquals(Integer.valueOf(3), rangeConverter.convert("3"));
        // Inside the range
        assertEquals(Integer.valueOf(5), rangeConverter.convert("5"));

        // Verify that the delegate was actually invoked for the successful cases
        Mockito.verify(delegate).convert("3");
        Mockito.verify(delegate).convert("5");

        // ---- Failure conversions ----------------------------------------------------
        // Value below the minimum should cause IllegalArgumentException
        try {
            rangeConverter.convert("2");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Value equal to the exclusive maximum should also cause IllegalArgumentException
        try {
            rangeConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that the delegate was still called for the out‑of‑range values
        Mockito.verify(delegate).convert("2");
        Mockito.verify(delegate).convert("10");
    }
}
