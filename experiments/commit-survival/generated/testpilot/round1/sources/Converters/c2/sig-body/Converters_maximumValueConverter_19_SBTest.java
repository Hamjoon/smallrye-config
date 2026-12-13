package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // Arrange
        Comparator<Integer> comparator = Integer::compareTo;
        // a simple delegate that parses the string to Integer
        Converter<Integer> delegate = s -> Integer.valueOf(s);
        // spy the delegate to verify it is invoked
        @SuppressWarnings("unchecked")
        Converter<Integer> spyDelegate = Mockito.spy(delegate);

        // inclusive = true, max = 10
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(comparator, spyDelegate, 10, true);
        // inclusive = false, max = 10
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(comparator, spyDelegate, 10, false);

        // Act & Assert

        // 1. Values below the maximum are accepted by both converters
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        Mockito.verify(spyDelegate, Mockito.times(2)).convert("5");

        // 2. Value equal to the maximum is accepted only when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for exclusive max value");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured max value (10)
            assertTrue(e.getMessage().contains("10"));
        }

        // 3. Value greater than the maximum always fails
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > max (inclusive)");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("10"));
        }

        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value > max (exclusive)");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("10"));
        }

        // Verify that the delegate was called the expected number of times (4 successful parses)
        Mockito.verify(spyDelegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}
