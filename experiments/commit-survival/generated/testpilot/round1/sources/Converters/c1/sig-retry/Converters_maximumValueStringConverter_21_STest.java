package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate that converts a String to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", true);

        // Value below the maximum should be accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        Mockito.verify(delegate).convert("5");

        // Value equal to the maximum should be accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        Mockito.verify(delegate).convert("10");

        // Value above the maximum should cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", false);

        // Value below the maximum should still be accepted
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        // The delegate should have been called twice for "5" (once for inclusive, once for exclusive)
        Mockito.verify(delegate, Mockito.times(2)).convert("5");

        // Value equal to the maximum should now cause an exception
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
