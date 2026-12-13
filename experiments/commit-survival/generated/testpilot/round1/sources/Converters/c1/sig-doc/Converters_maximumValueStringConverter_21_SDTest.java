package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_21_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // -----------------------------------------------------------------
        // Setup a simple Integer converter and comparator
        // -----------------------------------------------------------------
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf; // converts a String to Integer

        // -----------------------------------------------------------------
        // 1. Inclusive maximum – value equal to the limit is accepted
        // -----------------------------------------------------------------
        String maxInclusive = "10";
        Converter<Integer> inclusiveConverter =
                Converters.maximumValueStringConverter(comparator, delegate, maxInclusive, true);

        // values below the maximum are converted normally
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is allowed when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // any value greater than the maximum must cause an IllegalArgumentException
        assertThrows(IllegalArgumentException.class, () -> inclusiveConverter.convert("11"));

        // -----------------------------------------------------------------
        // 2. Exclusive maximum – value equal to the limit is rejected
        // -----------------------------------------------------------------
        String maxExclusive = "10";
        Converter<Integer> exclusiveConverter =
                Converters.maximumValueStringConverter(comparator, delegate, maxExclusive, false);

        // values strictly below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // the maximum itself is NOT allowed when inclusive = false
        assertThrows(IllegalArgumentException.class, () -> exclusiveConverter.convert("10"));
        // values above the maximum are also rejected
        assertThrows(IllegalArgumentException.class, () -> exclusiveConverter.convert("11"));

        // -----------------------------------------------------------------
        // 3. The supplied maximum value itself must be convertible; otherwise
        //    the factory method should throw IllegalArgumentException
        // -----------------------------------------------------------------
        assertThrows(IllegalArgumentException.class,
                () -> Converters.maximumValueStringConverter(comparator, delegate, "notANumber", true));
    }
}
