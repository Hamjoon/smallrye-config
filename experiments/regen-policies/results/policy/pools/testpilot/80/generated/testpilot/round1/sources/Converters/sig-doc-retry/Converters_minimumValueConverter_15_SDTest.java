package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

import java.util.Comparator;

public class Converters_minimumValueConverter_15_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // Arrange – a simple Integer converter with natural ordering
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;
        Integer minimum = 10;

        // Inclusive = true – the minimum value itself is accepted
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(comparator, delegate, minimum, true);

        // Values above the minimum are accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        // The minimum value itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should contain information about the minimum value constraint
            assertThat(e.getMessage(), Matchers.containsString("minimum"));
            // Optionally verify that the message mentions the configured minimum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // Inclusive = false – the minimum value itself is NOT accepted
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(comparator, delegate, minimum, false);

        // Values above the minimum are still accepted
        assertEquals(Integer.valueOf(20), exclusiveConverter.convert("20"));

        // The minimum value must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("minimum"));
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // Values below the minimum are also rejected
        try {
            exclusiveConverter.convert("1");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("minimum"));
        }
    }
}
