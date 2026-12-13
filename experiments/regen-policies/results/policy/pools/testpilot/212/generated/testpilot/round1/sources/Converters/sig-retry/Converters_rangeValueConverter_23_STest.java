package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_STest {

    @Test
    public void testRangeValueConverter() {
        // Simple integer comparator and delegate that parses a String to Integer
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // 1. Inclusive range [10, 20] – a value inside the range should be accepted
        Converter<Integer> inclusive = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, true);
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));

        // 2. Lower bound exclusive (10, 20] – the exact lower bound must be rejected
        Converter<Integer> lowerExclusive = Converters.rangeValueConverter(comparator, delegate, 10, false, 20, true);
        try {
            lowerExclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 3. Upper bound exclusive [10, 20) – the exact upper bound must be rejected
        Converter<Integer> upperExclusive = Converters.rangeValueConverter(comparator, delegate, 10, true, 20, false);
        try {
            upperExclusive.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 4. Value below the minimum must be rejected
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 5. Value above the maximum must be rejected
        try {
            inclusive.convert("25");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
