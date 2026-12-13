package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

public class Converters_maximumValueStringConverter_21_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple Integer delegate converter
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> comparator = Integer::compareTo;

        // Inclusive maximum = 10
        Converter<Integer> inclusiveConv = Converters.maximumValueStringConverter(comparator, delegate, "10", true);

        // Values below the maximum should be accepted
        assertEquals(Integer.valueOf(5), inclusiveConv.convert("5"));
        // Value equal to the maximum should be accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConv.convert("10"));

        // Value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConv.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // Exclusive maximum = 10
        Converter<Integer> exclusiveConv = Converters.maximumValueStringConverter(comparator, delegate, "10", false);

        // Values below the maximum should still be accepted
        assertEquals(Integer.valueOf(9), exclusiveConv.convert("9"));

        // Value equal to the maximum must now fail
        try {
            exclusiveConv.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }
    }
}
