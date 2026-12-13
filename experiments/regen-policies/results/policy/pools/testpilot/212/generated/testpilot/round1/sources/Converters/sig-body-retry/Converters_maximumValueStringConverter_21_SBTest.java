package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class Converters_maximumValueStringConverter_21_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Inclusive maximum = 10
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", true);

        // Values below the maximum should be accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // Value equal to the maximum should be accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value above the maximum should cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Exclusive maximum = 10
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", false);

        // Values below the maximum should be accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // Value equal to the maximum should be rejected when inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Value above the maximum should also be rejected
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
