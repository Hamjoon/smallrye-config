package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueConverter_22_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Simple delegate that parses an integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive range [3,7]
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 3, true, 7, true);
        assertEquals(Integer.valueOf(3), inclusive.convert("3"));
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(7), inclusive.convert("7"));

        // Exclusive lower bound (3,7]
        Converter<Integer> exclLow = Converters.rangeValueConverter(delegate, 3, false, 7, true);
        try {
            exclLow.convert("3");
            fail("Expected IllegalArgumentException for exclusive lower bound");
        } catch (IllegalArgumentException ignored) {
        }

        // Exclusive upper bound [3,7)
        Converter<Integer> exclHigh = Converters.rangeValueConverter(delegate, 3, true, 7, false);
        try {
            exclHigh.convert("7");
            fail("Expected IllegalArgumentException for exclusive upper bound");
        } catch (IllegalArgumentException ignored) {
        }

        // Values outside the inclusive range should also fail
        try {
            inclusive.convert("2");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            inclusive.convert("8");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException ignored) {
        }
    }
}
