package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_21_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Arrange – a simple Integer comparator and a mock delegate that parses strings to integers
        Comparator<Integer> comparator = Integer::compareTo;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf((String) invocation.getArgument(0)));

        // Act – inclusive maximum (max = 10, inclusive = true)
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", true);

        // Verify that the delegate was asked to convert the maximum value during construction
        Mockito.verify(delegate).convert("10");

        // Assert – values at, below and above the maximum
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Act – exclusive maximum (max = 10, inclusive = false)
        // Reset mock interactions for clarity
        Mockito.reset(delegate);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf((String) invocation.getArgument(0)));

        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                comparator, delegate, "10", false);

        // Verify that the delegate was asked to convert the maximum value during construction
        Mockito.verify(delegate).convert("10");

        // Assert – values below the maximum succeed, the maximum itself fails
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
