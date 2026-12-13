package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class Converters_rangeValueStringConverter_25_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Simple integer converter and natural order comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // Create a range‑checking converter: [10,20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10", true,   // minimum = 10, inclusive
                "20", false   // maximum = 20, exclusive
        );

        // Value inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // Boundary checks
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // inclusive lower bound

        // Value below the minimum must cause IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Value equal to the exclusive upper bound must also cause IllegalArgumentException
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Creating the range converter with an invalid minimum string must fail immediately
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "notAnInt", true,
                    "20", true
            );
            fail("Expected IllegalArgumentException for invalid minimum value conversion");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
