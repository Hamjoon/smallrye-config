package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // --------------------------------------------------------------------
        // 1. Set up a delegate converter that works for Integer values.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("5")).thenReturn(5);

        // --------------------------------------------------------------------
        // 2. Inclusive minimum (value >= 10 is accepted)
        // --------------------------------------------------------------------
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "10", true);

        // valid values
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // value below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 3. Exclusive minimum (value > 10 is accepted)
        // --------------------------------------------------------------------
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);

        // valid value
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // value equal to the minimum must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected path
        }

        // --------------------------------------------------------------------
        // 4. Verify that an IllegalArgumentException is thrown when the
        //    supplied minimum value cannot be converted by the delegate.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("abc")).thenThrow(new IllegalArgumentException("cannot convert"));

        try {
            Converters.minimumValueStringConverter(badDelegate, "abc", true);
            fail("Expected IllegalArgumentException when the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
