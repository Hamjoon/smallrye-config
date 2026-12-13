package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_rangeValueConverter_22_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive range [1,10] – value 5 should be accepted
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 1, true, 10, true);
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));

        // Exclusive range (1,10) – value equal to the lower bound must be rejected
        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate, 1, false, 10, false);
        try {
            exclusive.convert("1");
            fail("Expected IllegalArgumentException because the value is outside the exclusive range");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending value and the bounds
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("1"),
                    Matchers.containsString("1"),
                    Matchers.containsString("10")
            ));
        }

        // Exclusive range (1,10) – value equal to the upper bound must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException because the value is outside the exclusive range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.allOf(
                    Matchers.containsString("10"),
                    Matchers.containsString("1"),
                    Matchers.containsString("10")
            ));
        }

        // Inclusive range [1,10] – value equal to the bounds must be accepted
        assertEquals(Integer.valueOf(1), inclusive.convert("1"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
    }
}
