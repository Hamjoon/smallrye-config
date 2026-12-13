package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;   // <-- corrected import
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // ---------- inclusive minimum ----------
        Converter<Integer> inclusive = Converters.minimumValueConverter(
                (String s) -> Integer.valueOf(s), // delegate converter
                5,                               // minimum value
                true);                           // inclusive

        // value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(6), inclusive.convert("6"));

        // value below the minimum must cause an exception
        try {
            inclusive.convert("4");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages; we only assert that it mentions the minimum
            assertThat(e.getMessage(), Matchers.containsString("minimum"));
        }

        // ---------- exclusive minimum ----------
        Converter<Integer> exclusive = Converters.minimumValueConverter(
                (String s) -> Integer.valueOf(s), // delegate converter
                5,                               // minimum value
                false);                          // exclusive

        // value equal to the minimum must be rejected
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value equal to the exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("minimum"));
        }

        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(6), exclusive.convert("6"));
    }
}
