package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // Arrange – a simple Integer comparator and a delegate that parses strings to Integer
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;
        Integer maxValue = 10;

        // Inclusive = true – values up to and including the max should be accepted
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(comparator, delegate, maxValue, true);
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value greater than the inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – the converter should reject values > max when inclusive
        }

        // Inclusive = false – only values strictly less than the max should be accepted
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(comparator, delegate, maxValue, false);
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – the converter should reject values == max when exclusive
        }
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value greater than the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – the converter should reject values > max when exclusive
        }
    }
}
