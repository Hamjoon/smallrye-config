package io.smallrye.config;

import io.smallrye.config.Converter;               // <-- corrected import
import io.smallrye.config.spi.Converter;           // keep for compatibility if needed
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(java.util.Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // Arrange – a natural order comparator for Integer
        java.util.Comparator<Integer> comparator = Integer::compareTo;

        // Arrange – a mock delegate converter that simply parses the supplied string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("12")).thenReturn(12);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("9")).thenReturn(9);

        // Inclusive minimum (value 10 is allowed)
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,
                true);

        // Should accept values greater than the minimum
        assertEquals(Integer.valueOf(12), inclusiveConverter.convert("12"));
        // Should accept the minimum value itself when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Exclusive minimum (value 10 is NOT allowed)
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,
                false);

        // Should still accept values greater than the minimum
        assertEquals(Integer.valueOf(12), exclusiveConverter.convert("12"));

        // Should reject the minimum value when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected an IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // Expected path – the message should contain the configured minimum value
            assertTrue(expected.getMessage().contains("10"));
        }

        // Should also reject values below the minimum (both inclusive and exclusive)
        try {
            inclusiveConverter.convert("9");
            fail("Expected an IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("9"));
        }

        try {
            exclusiveConverter.convert("9");
            fail("Expected an IllegalArgumentException for value below the exclusive minimum");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("9"));
        }

        // Verify that the delegate was invoked for each conversion attempt (6 calls total)
        Mockito.verify(delegate, Mockito.times(6)).convert(Mockito.anyString());
    }
}
