package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_16_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---------- Inclusive minimum (>= 10) ----------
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
            // expected exception
        }

        // ---------- Exclusive minimum (> 10) ----------
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        // value equal to the minimum must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Invalid minimum value conversion ----------
        // Delegate that always fails conversion
        Converter<Integer> badDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                throw new NumberFormatException("cannot convert");
            }
        };
        try {
            Converters.minimumValueStringConverter(badDelegate, "notANumber", true);
            fail("Expected IllegalArgumentException when the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
