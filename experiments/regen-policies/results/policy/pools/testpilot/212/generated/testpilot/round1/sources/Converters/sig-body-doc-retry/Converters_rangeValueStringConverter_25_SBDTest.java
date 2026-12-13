package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        // Specific conversions for the min and max strings used during construction
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        // General conversion for any other numeric string
        Mockito.when(delegate.convert(Mockito.anyString())).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            return Integer.valueOf(s);
        });

        // -----------------------------------------------------------------
        // Inclusive range: [10, 20]
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueStringConverter(
                comparator, delegate, "10", true, "20", true);

        // Values inside the range are accepted
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // Value below the minimum must be rejected
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Value above the maximum must be rejected
        try {
            inclusive.convert("21");
            fail("Expected IllegalArgumentException for value above the inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Exclusive range: (10, 20)
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.rangeValueStringConverter(
                comparator, delegate, "10", false, "20", false);

        // Value strictly inside the range is accepted
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // Values equal to the bounds must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // Verify that conversion errors for the supplied min/max strings are propagated
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert min"));
        try {
            Converters.rangeValueStringConverter(comparator, badDelegate, "bad", true, "20", true);
            fail("Expected IllegalArgumentException because the minimum string could not be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
