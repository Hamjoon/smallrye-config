package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;

public class Converters_minimumValueStringConverter_17_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ---------- inclusive minimum ----------
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(
                Integer::compareTo,
                s -> Integer.valueOf(s),
                "10",
                true);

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

        // ---------- exclusive minimum ----------
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(
                Integer::compareTo,
                s -> Integer.valueOf(s),
                "10",
                false);

        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        // value equal to the minimum must be rejected when exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- invalid minimum value (cannot be converted) ----------
        try {
            Converters.minimumValueStringConverter(
                    Integer::compareTo,
                    s -> Integer.valueOf(s),
                    "notANumber",
                    true);
            fail("Expected IllegalArgumentException when the supplied minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
