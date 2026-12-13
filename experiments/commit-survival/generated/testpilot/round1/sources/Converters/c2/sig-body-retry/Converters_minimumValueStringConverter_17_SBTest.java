package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Comparator for Integer
        Comparator<Integer> intComparator = Integer::compareTo;

        // ---------- Inclusive = true ----------
        // Minimum value is 10, inclusive => 10 is allowed
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                intComparator, intConverter, "10", true);

        // Value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // Value lower than the minimum should be rejected
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // Expected – message should mention the minimum value (10)
            assertTrue(e.getMessage().contains("10"));
        }

        // ---------- Inclusive = false ----------
        // Minimum value is 10, exclusive => 10 is NOT allowed
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                intComparator, intConverter, "10", false);

        // Value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // Value equal to the minimum should be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // Expected – message should mention the minimum value (10)
            assertTrue(e.getMessage().contains("10"));
        }

        // Value lower than the minimum should also be rejected
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            // Expected – message should mention the minimum value (10)
            assertTrue(e.getMessage().contains("10"));
        }
    }
}
