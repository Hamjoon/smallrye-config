package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // Mock a simple delegate converter that just returns the Integer parsed from the string.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // --------------------------------------------------------------------
        // Exclusive maximum (inclusive = false)
        // --------------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // Value below the maximum should be accepted.
        assertThat(exclusive.convert("5"), Matchers.is(5));

        // Value equal to the maximum must be rejected when exclusive.
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should mention the maximum value; exact wording is not asserted.
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // Value above the maximum must be rejected.
        try {
            exclusive.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // --------------------------------------------------------------------
        // Inclusive maximum (inclusive = true)
        // --------------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // Value below the maximum should be accepted.
        assertThat(inclusive.convert("5"), Matchers.is(5));

        // Value equal to the maximum should be accepted when inclusive.
        assertThat(inclusive.convert("10"), Matchers.is(10));

        // Value above the maximum must still be rejected.
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // Verify that the delegate was invoked exactly once for each distinct input.
        Mockito.verify(delegate, Mockito.times(1)).convert("5");
        Mockito.verify(delegate, Mockito.times(2)).convert("10"); // called once by exclusive, once by inclusive
        Mockito.verify(delegate, Mockito.times(2)).convert("11"); // called once by exclusive, once by inclusive
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
