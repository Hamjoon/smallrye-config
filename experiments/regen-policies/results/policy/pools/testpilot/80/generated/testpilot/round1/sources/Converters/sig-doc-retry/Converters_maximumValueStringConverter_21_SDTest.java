package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple integer comparator and delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(comparator, delegate, "10", true);
        // value below the maximum
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // value exactly at the maximum (inclusive)
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // value above the maximum should fail
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(comparator, delegate, "10", false);
        // value below the maximum
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));
        // value equal to the maximum should fail when exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Invalid maximum value string ----------
        try {
            Converters.maximumValueStringConverter(comparator, delegate, "notANumber", true);
            fail("Expected IllegalArgumentException for an invalid maximum value string");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
