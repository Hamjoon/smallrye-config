package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

public class Converters_rangeValueConverter_23_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Simple integer delegate that parses the string
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        Comparator<Integer> naturalOrder = Integer::compareTo;

        // Inclusive range [10, 20]
        Converter<Integer> inclusive = Converters.rangeValueConverter(
                naturalOrder,
                delegate,
                10, true,
                20, true);

        // values inside the range should be converted correctly
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // values outside the range must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        try {
            inclusive.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // Exclusive range (10, 20) – both ends are not allowed
        Converter<Integer> exclusive = Converters.rangeValueConverter(
                naturalOrder,
                delegate,
                10, false,
                20, false);

        // value strictly inside the range works
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // boundary values must now fail
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }
    }
}
