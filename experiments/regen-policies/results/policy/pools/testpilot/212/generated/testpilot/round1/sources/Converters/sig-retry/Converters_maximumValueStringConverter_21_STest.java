package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

public class Converters_maximumValueStringConverter_21_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // Arrange – a simple Integer converter and natural ordering comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive maximum = 10
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", true);

        // Values below the maximum should be converted normally
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // The maximum itself is allowed when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Values above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // Exclusive maximum = 10 (value equal to 10 should be rejected)
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", false);

        // Value below the exclusive maximum is accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // Value equal to the maximum must be rejected when inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }
    }
}
