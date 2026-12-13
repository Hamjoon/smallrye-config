package io.smallrye.config;

import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;
import org.eclipse.microprofile.config.spi.Converter;

public class Converters_minimumValueConverter_15_STest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;
        // Simple delegate that parses a String into an Integer
        Converter<Integer> delegate = Integer::valueOf;

        // -----------------------------------------------------------------
        // Inclusive minimum (value >= 10 is allowed)
        // -----------------------------------------------------------------
        Converter<Integer> inclusiveConv = Converters.minimumValueConverter(comparator, delegate, 10, true);

        // Values at the boundary and above should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConv.convert("10"));
        assertEquals(Integer.valueOf(20), inclusiveConv.convert("20"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConv.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should mention the minimum constraint
            assertThat(e.getMessage(), Matchers.containsString("must not be less than"));
        }

        // -----------------------------------------------------------------
        // Exclusive minimum (value > 10 is required)
        // -----------------------------------------------------------------
        Converter<Integer> exclusiveConv = Converters.minimumValueConverter(comparator, delegate, 10, false);

        // Value strictly greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusiveConv.convert("11"));

        // Value equal to the minimum must be rejected
        try {
            exclusiveConv.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should mention the minimum constraint
            assertThat(e.getMessage(), Matchers.containsString("must not be less than"));
        }
    }
}
