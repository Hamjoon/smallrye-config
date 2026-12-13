package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_STest {

    @Test
    public void testRangeValueConverter() {
        // Delegate converter that parses an Integer from a String
        Converter<Integer> delegate = value -> Integer.valueOf(value);

        // Natural order comparator for Integer
        Comparator<Integer> comparator = Comparator.naturalOrder();

        // Define a range: [10, 20)  (10 inclusive, 20 exclusive)
        int min = 10;
        int max = 20;
        boolean minInclusive = true;
        boolean maxInclusive = false;

        // Build the range‑checking converter
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                min,
                minInclusive,
                max,
                maxInclusive
        );

        // ---- Values inside the range should be converted successfully ----
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // lower bound inclusive
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // ---- Values outside the range should cause an IllegalArgumentException ----
        // below minimum
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // expected – message is not asserted to keep the test independent of localisation
        }

        // above maximum (exclusive)
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // well above maximum
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            // expected
        }
    }
}
