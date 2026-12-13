package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Comparator for Integer values
        java.util.Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Create a range converter: [10, 20)  (10 inclusive, 20 exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value
                true,   // min inclusive
                "20",   // maximum value
                false   // max inclusive
        );

        // Values inside the range should be converted correctly
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15")); // normal interior value

        // Values equal to the exclusive upper bound must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted to keep the test robust against localisation
        }

        // Values below the lower bound must be rejected
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below the lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Values above the upper bound must be rejected
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above the upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
