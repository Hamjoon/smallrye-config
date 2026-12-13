package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_18_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- setup a delegate converter for Integer -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        when(delegate.convert("5")).thenReturn(5);
        when(delegate.convert("10")).thenReturn(10);
        when(delegate.convert("11")).thenReturn(11);
        when(delegate.convert("12")).thenReturn(12);

        // ----- inclusive maximum (max = 10, inclusive = true) -----
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(delegate, 10, true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // values above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value
            assertTrue(e.getMessage().contains("10"));
            // and indicate that the bound is inclusive
            assertTrue(e.getMessage().toLowerCase().contains("inclusive"));
        }

        // ----- exclusive maximum (max = 10, inclusive = false) -----
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(delegate, 10, false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));

        // the maximum itself must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value
            assertTrue(e.getMessage().contains("10"));
            // and indicate that the bound is exclusive
            assertTrue(e.getMessage().toLowerCase().contains("exclusive"));
        }

        // values above the maximum are also rejected
        try {
            exclusiveConverter.convert("12");
            fail("Expected IllegalArgumentException for value exceeding exclusive maximum");
        } catch (IllegalArgumentException e) {
            // same checks as above
            assertTrue(e.getMessage().contains("10"));
        }

        // Verify that the delegate was invoked the expected number of times for each argument
        verify(delegate, times(2)).convert("5");   // once for inclusive, once for exclusive
        verify(delegate, times(2)).convert("10");  // once for inclusive, once for exclusive
        verify(delegate, times(1)).convert("11"); // only the inclusive test
        verify(delegate, times(1)).convert("12"); // only the exclusive test
        verifyNoMoreInteractions(delegate);
    }
}
