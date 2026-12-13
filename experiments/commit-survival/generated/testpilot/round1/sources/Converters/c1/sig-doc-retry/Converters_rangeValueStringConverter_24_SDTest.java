package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // a simple delegate that parses integers
        Converter<Integer> delegate = Integer::valueOf;

        // create a range‑checking converter: [10, 20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10",   // minimum value
                true,   // min inclusive
                "20",   // maximum value
                false   // max exclusive
        );

        // value inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // value equal to the inclusive minimum should be accepted
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // value equal to the exclusive maximum must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value below the minimum must be rejected
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // creation must fail if the supplied minimum cannot be converted
        try {
            Converters.rangeValueStringConverter(delegate, "abc", true, "20", true);
            fail("Expected IllegalArgumentException for non‑numeric minimum value");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // creation must fail if the supplied maximum cannot be converted
        try {
            Converters.rangeValueStringConverter(delegate, "10", true, "xyz", true);
            fail("Expected IllegalArgumentException for non‑numeric maximum value");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
