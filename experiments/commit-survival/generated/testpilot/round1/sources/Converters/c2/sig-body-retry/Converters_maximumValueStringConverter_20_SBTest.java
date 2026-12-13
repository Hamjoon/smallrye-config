package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_20_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // a simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // inclusive = true, maximum value = 10
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (inclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // inclusive = false, maximum value = 10 (i.e. value must be < 10)
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value == maximum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            exclusive.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (exclusive)");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
