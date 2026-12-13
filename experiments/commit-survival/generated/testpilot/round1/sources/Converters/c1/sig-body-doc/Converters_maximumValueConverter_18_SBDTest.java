package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- Arrange -------------------------------------------------------
        // Mock a simple delegate converter for Integer values.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // The delegate simply parses the string to an Integer.
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);

        // Inclusive maximum = 10
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(delegate, 10, true);
        // Exclusive maximum = 10
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(delegate, 10, false);

        // ----- Act & Assert ---------------------------------------------------
        // 1. Values below the maximum are accepted for both converters.
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        Mockito.verify(delegate, Mockito.times(2)).convert("5");

        // 2. Value equal to the maximum is accepted only when inclusive = true.
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        Mockito.verify(delegate, Mockito.times(1)).convert("10"); // only called once so far

        // 3. Value equal to the maximum with exclusive = false must fail.
        try {
            exclusiveConverter.convert("10");
            fail("Expected an IllegalArgumentException because the value equals the exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured maximum value.
            assertThat(e.getMessage(), containsString("10"));
        }

        // 4. Values above the maximum must fail for both converters.
        try {
            inclusiveConverter.convert("15");
            fail("Expected an IllegalArgumentException because the value exceeds the inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("10"));
        }

        try {
            exclusiveConverter.convert("15");
            fail("Expected an IllegalArgumentException because the value exceeds the exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("10"));
        }

        // Verify that the delegate was invoked for the values that passed the range check.
        Mockito.verify(delegate, Mockito.times(1)).convert("15"); // called once for inclusive case before exception
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
