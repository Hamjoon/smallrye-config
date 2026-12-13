package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

public class Converters_rangeValueConverter_23_SDTest {

    @Test
    public void testRangeValueConverter() {
        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // Build a range‑checking converter for the inclusive range [10, 20]
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                true,             // minimum inclusive
                20,               // maximum value
                true);            // maximum inclusive

        // ---- Values inside the range should be accepted ----
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(20), rangeConverter.convert("20")); // upper bound inclusive

        // ---- Values below the minimum should cause an exception ----
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("9"));
        }

        // ---- Values above the maximum should cause an exception ----
        try {
            rangeConverter.convert("21");
            fail("Expected IllegalArgumentException for value above the maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("21"));
        }
    }
}
