package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.eclipse.microprofile.config.ConfigException;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Comparator;

public class Converters_rangeValueConverter_23_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that parses a String into Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Test inclusive minimum, exclusive maximum (10 <= x < 20) ----
        Converter<Integer> inclusiveMinExclusiveMax = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,          // minimum value
                true,        // min inclusive
                20,          // maximum value
                false        // max exclusive
        );

        // Value inside the range
        assertEquals(Integer.valueOf(15), inclusiveMinExclusiveMax.convert("15"));
        // Value exactly at the inclusive minimum
        assertEquals(Integer.valueOf(10), inclusiveMinExclusiveMax.convert("10"));

        // Value at the exclusive maximum must fail
        try {
            inclusiveMinExclusiveMax.convert("20");
            fail("Expected ConfigException for value equal to exclusive maximum");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // ---- Test exclusive minimum, inclusive maximum (10 < x <= 20) ----
        Converter<Integer> exclusiveMinInclusiveMax = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,          // minimum value
                false,       // min exclusive
                20,          // maximum value
                true         // max inclusive
        );

        // Value just above the exclusive minimum
        assertEquals(Integer.valueOf(11), exclusiveMinInclusiveMax.convert("11"));
        // Value exactly at the inclusive maximum
        assertEquals(Integer.valueOf(20), exclusiveMinInclusiveMax.convert("20"));

        // Value at the exclusive minimum must fail
        try {
            exclusiveMinInclusiveMax.convert("10");
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
    }
}
