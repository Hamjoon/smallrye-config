package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_18_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // the maximum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // a value above the maximum must cause an IllegalArgumentException
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the message contains the max value
            assertTrue(expected.getMessage().contains("10"));
        }

        // ---------- exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // the maximum itself must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected path – optionally verify the message contains the max value
            assertTrue(expected.getMessage().contains("10"));
        }
    }
}
