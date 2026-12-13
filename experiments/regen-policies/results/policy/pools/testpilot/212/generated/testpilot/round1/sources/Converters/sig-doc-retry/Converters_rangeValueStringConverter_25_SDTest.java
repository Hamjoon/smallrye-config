package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Comparator, Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_25_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // A simple delegate that parses integers
        Converter<Integer> delegate = Integer::valueOf;

        // Natural order comparator for integers
        Comparator<Integer> comparator = Comparator.naturalOrder();

        // Build a range‑checking converter for the inclusive range [10,20]
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value as string
                true,   // minimum inclusive
                "20",   // maximum value as string
                true    // maximum inclusive
        );

        // Values inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20")); // upper bound inclusive

        // Values below the minimum should cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Values above the maximum should cause an IllegalArgumentException
        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that an illegal minimum value (that cannot be parsed) causes failure at creation time
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "not-an-int", // illegal minimum
                    true,
                    "20",
                    true
            );
            fail("Expected IllegalArgumentException when minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that an illegal maximum value (that cannot be parsed) causes failure at creation time
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "10",
                    true,
                    "not-an-int", // illegal maximum
                    true
            );
            fail("Expected IllegalArgumentException when maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
