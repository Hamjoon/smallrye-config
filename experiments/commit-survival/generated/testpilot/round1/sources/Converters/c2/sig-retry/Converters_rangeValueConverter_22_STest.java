package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_STest {

    @Test
    public void testRangeValueConverter() {
        // Simple delegate that parses an integer from a string
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Inclusive range [10, 20] ----
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 10, true, 20, true);

        // Values inside the range should be returned unchanged
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(20), inclusive.convert("20")); // upper bound inclusive

        // Values outside the range must cause an IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> inclusive.convert("9"));
        assertThrows(IllegalArgumentException.class, () -> inclusive.convert("21"));

        // ---- Exclusive range (10, 20) ----
        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate, 10, false, 20, false);

        // Values strictly inside the range are accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        assertEquals(Integer.valueOf(19), exclusive.convert("19"));

        // Boundary values are rejected because the bounds are exclusive
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert("20"));
    }
}
