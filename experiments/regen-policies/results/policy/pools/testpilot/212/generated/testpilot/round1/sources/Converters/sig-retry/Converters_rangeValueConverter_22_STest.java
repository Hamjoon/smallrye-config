package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_STest {

    @Test
    public void testRangeValueConverter() {
        // Mock a simple delegate that just returns the Integer parsed from the string.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("2")).thenReturn(2);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // Create a range converter: [3,10)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 3, true, 10, false);

        // Values inside the range should be returned unchanged.
        assertEquals(Integer.valueOf(3), rangeConverter.convert("3"));
        assertEquals(Integer.valueOf(5), rangeConverter.convert("5"));
        assertEquals(Integer.valueOf(9), rangeConverter.convert("9"));

        // Verify that the delegate was actually invoked for the accepted values.
        Mockito.verify(delegate).convert("3");
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("9");

        // Value equal to the exclusive upper bound must be rejected.
        try {
            rangeConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be less than"));
        }

        // Value below the inclusive lower bound must be rejected.
        try {
            rangeConverter.convert("2");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be greater than"));
        }

        // Value above the exclusive upper bound must be rejected.
        try {
            rangeConverter.convert("11");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be less than"));
        }

        // -----------------------------------------------------------------
        // Additional sanity check: exclusive lower bound.
        // Create a range converter: (3,10]  (min exclusive, max inclusive)
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueConverter(delegate, 3, false, 10, true);

        // Lower bound itself must be rejected.
        try {
            exclusiveMinConverter.convert("3");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("must be greater than"));
        }

        // Upper bound inclusive should be accepted.
        assertEquals(Integer.valueOf(10), exclusiveMinConverter.convert("10"));
        Mockito.verify(delegate).convert("10");
    }
}
