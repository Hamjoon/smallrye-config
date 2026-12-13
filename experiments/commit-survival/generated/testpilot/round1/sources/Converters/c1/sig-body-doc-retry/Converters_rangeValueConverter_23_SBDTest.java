package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // Simple Integer comparator and a delegate that parses the string to Integer
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Inclusive range [5,10] ----
        Converter<Integer> inclusive = Converters.rangeValueConverter(
                comparator,
                delegate,
                5, true,          // minimum 5 inclusive
                10, true);        // maximum 10 inclusive

        // values inside the range should be converted correctly
        assertEquals(Integer.valueOf(7), inclusive.convert("7"));
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));   // lower bound inclusive
        assertEquals(Integer.valueOf(10), inclusive.convert("10")); // upper bound inclusive

        // values outside the range must cause IllegalArgumentException
        try {
            inclusive.convert("4");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("5"));
        }

        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // ---- Exclusive range (5,10) ----
        Converter<Integer> exclusive = Converters.rangeValueConverter(
                comparator,
                delegate,
                5, false,         // minimum 5 exclusive
                10, false);       // maximum 10 exclusive

        // a value strictly inside the range works
        assertEquals(Integer.valueOf(6), exclusive.convert("6"));

        // lower bound exclusive – should fail
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("5"));
        }

        // upper bound exclusive – should fail
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
    }
}
