package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // A simple comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // A delegate converter that parses an Integer from its String representation
        Converter<Integer> delegate = Integer::valueOf;

        // --------------------------------------------------------------------
        // 1) Normal creation – valid min / max values, inclusive bounds
        // --------------------------------------------------------------------
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value
                true,   // min inclusive
                "20",   // maximum value
                true    // max inclusive
        );

        // Values inside the range should be converted successfully
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // Inclusive boundaries should also be accepted
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20"));

        // Values outside the range must cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // 2) Creation with non‑convertible minimum value – should fail early
        // --------------------------------------------------------------------
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "not-a-number", // invalid minimum
                    true,
                    "20",
                    true
            );
            fail("Expected IllegalArgumentException because minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // 3) Creation with non‑convertible maximum value – should fail early
        // --------------------------------------------------------------------
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "10",
                    true,
                    "NaN", // invalid maximum
                    true
            );
            fail("Expected IllegalArgumentException because maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // --------------------------------------------------------------------
        // 4) Exclusive bounds – verify that the limits themselves are rejected
        // --------------------------------------------------------------------
        Converter<Integer> exclusiveRange = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",
                false, // exclusive minimum
                "20",
                false  // exclusive maximum
        );

        // Inside the range works
        assertEquals(Integer.valueOf(15), exclusiveRange.convert("15"));

        // Boundaries are now illegal
        try {
            exclusiveRange.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            exclusiveRange.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
