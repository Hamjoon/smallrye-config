package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple integer comparator and delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive minimum ----------
        Converter<Integer> inclusiveConv = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",          // minimum value as string
                true);         // inclusive

        // value equal to the minimum is accepted
        assertEquals(Integer.valueOf(10), inclusiveConv.convert("10"));
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(15), inclusiveConv.convert("15"));

        // value below the minimum must be rejected
        try {
            inclusiveConv.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Exclusive minimum ----------
        Converter<Integer> exclusiveConv = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",          // same minimum value
                false);        // exclusive

        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusiveConv.convert("11"));

        // value equal to the minimum must be rejected when exclusive
        try {
            exclusiveConv.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // value below the minimum must also be rejected
        try {
            exclusiveConv.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Invalid minimum string ----------
        // The factory method should fail when the supplied minimum value cannot be converted
        try {
            Converters.minimumValueStringConverter(comparator, delegate, "not-a-number", true);
            fail("Expected IllegalArgumentException for an invalid minimum value string");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
