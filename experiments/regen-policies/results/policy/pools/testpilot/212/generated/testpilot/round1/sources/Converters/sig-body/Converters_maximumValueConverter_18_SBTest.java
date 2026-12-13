package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_18_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // The maximum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Values above the maximum must cause an exception
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // Values strictly below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // The maximum itself must cause an exception when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – nothing to do
        }
    }
}
