package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Inclusive lower, exclusive upper (10 <= x < 20) ----
        Converter<Integer> inclusiveLowerExclusiveUpper = Converters.rangeValueStringConverter(
                delegate,
                "10",   // minimum value
                true,   // min inclusive
                "20",   // maximum value
                false   // max exclusive
        );

        // value inside the range
        assertEquals(Integer.valueOf(15), inclusiveLowerExclusiveUpper.convert("15"));
        // value exactly at the inclusive lower bound
        assertEquals(Integer.valueOf(10), inclusiveLowerExclusiveUpper.convert("10"));
        // value equal to the exclusive upper bound must fail
        try {
            inclusiveLowerExclusiveUpper.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value below the lower bound must fail
        try {
            inclusiveLowerExclusiveUpper.convert("9");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---- Exclusive lower, inclusive upper (10 < x <= 20) ----
        Converter<Integer> exclusiveLowerInclusiveUpper = Converters.rangeValueStringConverter(
                delegate,
                "10",   // minimum value
                false,  // min exclusive
                "20",   // maximum value
                true    // max inclusive
        );

        // value exactly at the inclusive upper bound
        assertEquals(Integer.valueOf(20), exclusiveLowerInclusiveUpper.convert("20"));
        // value equal to the exclusive lower bound must fail
        try {
            exclusiveLowerInclusiveUpper.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value inside the range
        assertEquals(Integer.valueOf(15), exclusiveLowerInclusiveUpper.convert("15"));
    }
}
