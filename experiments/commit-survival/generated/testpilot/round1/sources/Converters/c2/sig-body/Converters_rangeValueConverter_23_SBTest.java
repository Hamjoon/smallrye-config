package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_SBTest {

    @Test
    public void testRangeValueConverter() {
        // A simple integer converter that parses the string
        Converter<Integer> delegate = s -> Integer.valueOf(s);
        Comparator<Integer> comparator = Integer::compare;

        // Inclusive range [10, 20]
        Converter<Integer> inclusive = Converters.rangeValueConverter(comparator, delegate,
                10, true, 20, true);

        // value inside the range – should succeed
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));

        // value equal to the lower bound – should succeed because inclusive
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // value equal to the upper bound – should succeed because inclusive
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // value below the lower bound – should throw IllegalArgumentException
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // value above the upper bound – should throw IllegalArgumentException
        try {
            inclusive.convert("25");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // Exclusive range (10, 20)
        Converter<Integer> exclusive = Converters.rangeValueConverter(comparator, delegate,
                10, false, 20, false);

        // value strictly inside the range – should succeed
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // value equal to the lower bound – should fail because exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // value equal to the upper bound – should fail because exclusive
        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }
    }
}
