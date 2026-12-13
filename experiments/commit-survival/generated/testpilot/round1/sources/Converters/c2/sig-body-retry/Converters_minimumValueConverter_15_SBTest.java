package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueConverter_15_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Simple delegate that parses an integer from a string
        Converter<Integer> delegate = Integer::valueOf;
        // Natural order comparator for integers
        Comparator<Integer> comparator = Integer::compareTo;

        // ---- Inclusive minimum (value >= 10 is allowed) ----
        Converter<Integer> inclusive = Converters.minimumValueConverter(comparator, delegate, 10, true);

        // Values above the minimum should be returned unchanged
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        // The exact minimum value is allowed when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---- Exclusive minimum (value > 10 is required) ----
        Converter<Integer> exclusive = Converters.minimumValueConverter(comparator, delegate, 10, false);

        // Values above the minimum are still allowed
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));
        // The exact minimum value is NOT allowed when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Values below the minimum also cause an exception
        try {
            exclusive.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
