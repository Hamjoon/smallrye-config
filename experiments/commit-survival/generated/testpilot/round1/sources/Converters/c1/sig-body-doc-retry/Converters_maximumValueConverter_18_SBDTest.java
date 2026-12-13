package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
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
        // exclusive case should throw
        try {
            exclusiveConverter.convert("10");
            fail("Expected an IllegalArgumentException because the value equals the exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), containsString("10"));
        }
        Mockito.verify(delegate, Mockito.times(2)).convert("10"); // called for both converters

        // 3. Values above the maximum must fail for both converters.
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
        Mockito.verify(delegate, Mockito.times(2)).convert("15"); // called for both converters

        // Verify that no other interactions happened with the delegate.
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
