package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compare;

        // Simple delegate converter that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Create a range‑checking converter for the inclusive range [10, 20]
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value (inclusive)
                true,
                "20",   // maximum value (inclusive)
                true);

        // Values inside the range should be converted successfully
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // min inclusive
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20")); // max inclusive

        // Values below the minimum must cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Values above the maximum must cause an IllegalArgumentException
        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above the maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // If the supplied minimum or maximum strings cannot be converted by the delegate,
        // the factory method itself must throw IllegalArgumentException
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "notAnInt", // invalid minimum
                    true,
                    "20",
                    true);
            fail("Expected IllegalArgumentException for invalid minimum value");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "10",
                    true,
                    "notAnInt", // invalid maximum
                    true);
            fail("Expected IllegalArgumentException for invalid maximum value");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
