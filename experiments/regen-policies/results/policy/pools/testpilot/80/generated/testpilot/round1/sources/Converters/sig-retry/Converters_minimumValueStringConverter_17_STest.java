package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple Integer converter that just parses the string
        Converter<Integer> delegate = Integer::valueOf;
        Comparator<Integer> comparator = Integer::compareTo;

        // ---- Exclusive minimum (value must be > 10) ----
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                false);

        // Value greater than minimum should succeed
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));

        // Value equal to minimum should fail (exclusive)
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted, only the exception type
        }

        // Value lower than minimum should also fail
        try {
            exclusive.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---- Inclusive minimum (value must be >= 10) ----
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                true);

        // Value equal to minimum should succeed (inclusive)
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Value greater than minimum should also succeed
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));

        // Value lower than minimum should fail
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
