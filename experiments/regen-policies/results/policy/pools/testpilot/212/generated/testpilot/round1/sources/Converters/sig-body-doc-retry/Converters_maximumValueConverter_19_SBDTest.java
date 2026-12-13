package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- setup -----
        // Simple delegate that parses an integer from a string
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Natural order comparator for integers
        Comparator<Integer> comparator = Integer::compareTo;

        // inclusive = true, maximum = 10
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, 10, true);

        // inclusive = false, maximum = 10
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, 10, false);

        // ----- happy path (inclusive) -----
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // exactly the maximum value is allowed when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // ----- happy path (exclusive) -----
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        // exactly the maximum value must be rejected when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages and mention the maximum value
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ----- out‑of‑range (inclusive) -----
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value greater than inclusive maximum");
        } catch (IllegalArgumentException e) {
            // Verify that the exception message mentions the configured maximum value
            assertTrue(e.getMessage().contains("maximum"));
        }

        // ----- out‑of‑range (exclusive) -----
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value greater than exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("maximum"));
        }
    }
}
