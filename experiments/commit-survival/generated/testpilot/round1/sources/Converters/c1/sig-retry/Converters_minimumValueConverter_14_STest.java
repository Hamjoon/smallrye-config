package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_STest {

    @Test
    public void testMinimumValueConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // delegate returns the integer parsed from the string
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("6")).thenReturn(6);
        Mockito.when(delegate.convert("4")).thenReturn(4);

        // inclusive = true, minimum = 5
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 5, true);
        // inclusive = false, minimum = 5
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 5, false);

        // ----- act & assert --------------------------------------------------
        // 1. Value equal to the minimum passes when inclusive
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));

        // 2. Value greater than the minimum passes for both inclusive and exclusive
        assertEquals(Integer.valueOf(6), inclusiveConverter.convert("6"));
        assertEquals(Integer.valueOf(6), exclusiveConverter.convert("6"));

        // 3. Value equal to the minimum fails when exclusive
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException because value equals the exclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages and contain the minimum value
            assertTrue(e.getMessage().contains("5"));
        }

        // 4. Value lower than the minimum fails for both converters
        try {
            inclusiveConverter.convert("4");
            fail("Expected IllegalArgumentException because value is below the inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("5"));
        }

        try {
            exclusiveConverter.convert("4");
            fail("Expected IllegalArgumentException because value is below the exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("5"));
        }

        // Verify that the delegate was invoked for each conversion attempt
        Mockito.verify(delegate, Mockito.times(6)).convert(Mockito.anyString());
    }
}
