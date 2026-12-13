package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter that simply returns the parsed integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // 1. Non‑inclusive minimum: values < 10 or == 10 must be rejected
        // -----------------------------------------------------------------
        Converter<Integer> nonInclusive = Converters.minimumValueConverter(comparator, delegate, 10, false);

        // value below the minimum → exception
        try {
            nonInclusive.convert("9");
            fail("Expected IllegalArgumentException for value below the minimum (non‑inclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value equal to the minimum but not inclusive → exception
        try {
            nonInclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to the minimum (non‑inclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // -----------------------------------------------------------------
        // 2. Inclusive minimum: value == 10 must be accepted
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.minimumValueConverter(comparator, delegate, 10, true);
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // a value greater than the minimum should also be accepted
        assertEquals(Integer.valueOf(11), inclusive.convert("11"));

        // -----------------------------------------------------------------
        // Verify that the delegate converter was invoked the expected number of times
        // -----------------------------------------------------------------
        // Calls performed:
        // - nonInclusive.convert("9")
        // - nonInclusive.convert("10")
        // - inclusive.convert("10")
        // - inclusive.convert("11")
        Mockito.verify(delegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}
