package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config.ConfigException;
import org.hamcrest.MatcherAssert;
import org.hamcrest.Matchers;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_SDTest {

    @Test
    public void testRangeValueConverter() {
        // ----- setup -----
        // Simple integer delegate converter
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Inclusive range [10, 20]
        Converter<Integer> inclusiveConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10, true,
                20, true);

        // Exclusive lower bound (10, 20]
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10, false,
                20, true);

        // ----- valid conversions -----
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(20), inclusiveConverter.convert("20"));

        // ----- out‑of‑range conversions (inclusive) -----
        try {
            inclusiveConverter.convert("5");
            fail("Expected ConfigException for value below minimum");
        } catch (ConfigException e) {
            MatcherAssert.assertThat(e.getMessage(), Matchers.containsString("5"));
        }

        try {
            inclusiveConverter.convert("25");
            fail("Expected ConfigException for value above maximum");
        } catch (ConfigException e) {
            MatcherAssert.assertThat(e.getMessage(), Matchers.containsString("25"));
        }

        // ----- out‑of‑range conversions (exclusive lower bound) -----
        try {
            exclusiveMinConverter.convert("10"); // 10 is not allowed because min is exclusive
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException e) {
            MatcherAssert.assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // value inside exclusive range should succeed
        assertEquals(Integer.valueOf(11), exclusiveMinConverter.convert("11"));
    }
}
