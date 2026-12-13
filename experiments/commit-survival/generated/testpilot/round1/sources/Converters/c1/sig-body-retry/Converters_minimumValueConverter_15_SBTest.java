package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueConverter_15_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that parses the string to an Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive = true ----------
        Converter<Integer> inclusive = Converters.minimumValueConverter(comparator, delegate, 10, true);

        // Values equal to or greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(25), inclusive.convert("25"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally verify the message contains the word “minimum”
            assertTrue(expected.getMessage().toLowerCase().contains("minimum"));
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusive = Converters.minimumValueConverter(comparator, delegate, 10, false);

        // Values strictly greater than the minimum should be accepted
        assertEquals(Integer.valueOf(25), exclusive.convert("25"));

        // Values equal to the minimum must be rejected when exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally verify the message contains the word “minimum”
            assertTrue(expected.getMessage().toLowerCase().contains("minimum"));
        }

        // Values below the minimum must also be rejected
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value below the exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
