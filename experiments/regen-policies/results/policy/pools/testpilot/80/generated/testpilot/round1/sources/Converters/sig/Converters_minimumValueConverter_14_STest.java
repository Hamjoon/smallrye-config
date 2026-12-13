package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_minimumValueConverter_14_STest {

    @Test
    public void testMinimumValueConverter() {
        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive minimum = 10
        Converter<Integer> inclusive = Converters.minimumValueConverter(delegate, 10, true);
        // Values equal to or greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(25), inclusive.convert("25"));
        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Exclusive minimum = 10
        Converter<Integer> exclusive = Converters.minimumValueConverter(delegate, 10, false);
        // Values strictly greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        assertEquals(Integer.valueOf(100), exclusive.convert("100"));
        // Value equal to the minimum must cause an IllegalArgumentException
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // Value below the minimum must also cause an IllegalArgumentException
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
