package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_16_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // a simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        /* ---------- inclusive minimum (value >= 10) ---------- */
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "10", true);

        // value equal to the minimum is accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), inclusive.convert("11"));
        // value lower than the minimum must be rejected
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        /* ---------- exclusive minimum (value > 10) ---------- */
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);

        // value equal to the minimum is rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        // value lower than the minimum is rejected
        try {
            exclusive.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        /* ---------- illegal minimum value string ---------- */
        try {
            Converters.minimumValueStringConverter(delegate, "not-a-number", true);
            fail("Expected IllegalArgumentException when the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
