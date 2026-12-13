package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;
        Comparator<Integer> comparator = Integer::compareTo;

        /* -------------------------------------------------
         *  Inclusive = true
         * ------------------------------------------------- */
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                true);

        // value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // value lower than the minimum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        /* -------------------------------------------------
         *  Inclusive = false
         * ------------------------------------------------- */
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                false);

        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // value equal to the minimum must be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        /* -------------------------------------------------
         *  Invalid minimum value (cannot be converted)
         * ------------------------------------------------- */
        try {
            Converters.minimumValueStringConverter(
                    comparator,
                    delegate,
                    "not-a-number",
                    true);
            fail("Expected IllegalArgumentException when the supplied minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
