package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_minimumValueConverter_14_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive minimum = 10
        Converter<Integer> inclusive = Converters.minimumValueConverter(delegate, 10, true);
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Exclusive minimum = 10
        Converter<Integer> exclusive = Converters.minimumValueConverter(delegate, 10, false);
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
