package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // a simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // inclusive = true : the maximum value itself is allowed
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // inclusive = false : the maximum value is *not* allowed
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        try {
            exclusive.convert("10");
            fail("Expected an exception because the value equals the exclusive maximum");
        } catch (Exception e) {
            // The exact exception type is implementation‑specific, but it must contain a message
            // that mentions the maximum value constraint.
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }
    }
}
