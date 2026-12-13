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

        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive minimum (value >= 10 is allowed) ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                comparator, delegate, 10, true);

        // Values at, above and below the minimum
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- Exclusive minimum (value > 10 is allowed) ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                comparator, delegate, 10, false);

        // Values above the minimum and at the exclusive boundary
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
