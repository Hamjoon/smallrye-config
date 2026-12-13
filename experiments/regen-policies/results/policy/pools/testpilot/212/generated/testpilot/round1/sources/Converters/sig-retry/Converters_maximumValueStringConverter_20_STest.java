package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);

        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // The maximum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Values above the maximum must cause an IllegalArgumentException
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured maximum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);

        // Values strictly below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // The maximum itself must be rejected when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
    }
}
