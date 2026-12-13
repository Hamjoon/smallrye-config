package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class Converters_minimumValueConverter_15_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Arrange: natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // Delegate converter that parses a String into Integer
        Converter<Integer> delegate = Integer::valueOf;
        // Minimum value to enforce
        Integer minimum = 10;

        // Inclusive case: value equal to minimum should be accepted
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(comparator, delegate, minimum, true);
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value below minimum must cause IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Exclusive case: value equal to minimum must be rejected
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(comparator, delegate, minimum, false);
        assertEquals(Integer.valueOf(20), exclusiveConverter.convert("20"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that the delegate conversion exception is propagated
        try {
            inclusiveConverter.convert("not-a-number");
            fail("Expected NumberFormatException from delegate converter");
        } catch (NumberFormatException expected) {
            // expected
        }
    }
}
