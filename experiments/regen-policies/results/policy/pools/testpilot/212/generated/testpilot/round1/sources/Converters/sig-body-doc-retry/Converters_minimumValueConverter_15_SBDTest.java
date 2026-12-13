package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---- Inclusive minimum (value >= 5) ----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(comparator, delegate, 5, true);

        // Values that satisfy the inclusive minimum
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value that violates the inclusive minimum should cause an exception
        try {
            inclusiveConverter.convert("4");
            fail("Expected an IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages; we only verify the type here.
            assertTrue(e.getMessage().contains("minimum"));
        }

        // ---- Exclusive minimum (value > 5) ----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(comparator, delegate, 5, false);

        // Values that satisfy the exclusive minimum
        assertEquals(Integer.valueOf(6), exclusiveConverter.convert("6"));
        assertEquals(Integer.valueOf(100), exclusiveConverter.convert("100"));

        // Value equal to the minimum should now fail
        try {
            exclusiveConverter.convert("5");
            fail("Expected an IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("minimum"));
        }

        // Value below the exclusive minimum should also fail
        try {
            exclusiveConverter.convert("3");
            fail("Expected an IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("minimum"));
        }
    }
}
