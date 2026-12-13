package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.hamcrest.MatcherAssert;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_STest {

    @Test
    public void testMaximumValueConverter() {
        // natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // inclusive = true : values up to and including the maximum are accepted
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(comparator, delegate, 10, true);
        assertEquals(Integer.valueOf(9), inclusiveConverter.convert("9"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding the inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally verify the message contains the maximum value
            MatcherAssert.assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("10"));
        }

        // inclusive = false : only values strictly less than the maximum are accepted
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(comparator, delegate, 10, false);
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – optionally verify the message contains the maximum value
            MatcherAssert.assertThat(expected.getMessage(),
                    org.hamcrest.Matchers.containsString("10"));
        }
    }
}
