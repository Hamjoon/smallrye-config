package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // Build a range‑checking converter: minimum 10 (inclusive), maximum 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(delegate,
                "10", true,   // minimum value, inclusive
                "20", false); // maximum value, exclusive

        // ---- happy path ----------------------------------------------------
        // value strictly inside the range
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // value equal to the inclusive minimum
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // ---- out‑of‑range values -------------------------------------------
        // value equal to the exclusive maximum must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // value below the minimum must be rejected
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // ---- illegal min / max specifications -------------------------------
        // a delegate that always fails conversion (simulates a bad number format)
        Converter<Integer> badDelegate = s -> {
            throw new NumberFormatException("cannot parse");
        };

        // an illegal minimum value string should cause the factory method to throw
        try {
            Converters.rangeValueStringConverter(badDelegate, "notANumber", true, "20", true);
            fail("Expected IllegalArgumentException because minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }

        // an illegal maximum value string should also cause the factory method to throw
        try {
            Converters.rangeValueStringConverter(delegate, "10", true, "notANumber", true);
            fail("Expected IllegalArgumentException because maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected behaviour
        }
    }
}
