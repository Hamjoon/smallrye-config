package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Comparator;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // ------------------------------------------------------------
        // Arrange – a simple Integer comparator and a mock delegate
        // ------------------------------------------------------------
        Comparator<Integer> comparator = Integer::compareTo;

        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // ------------------------------------------------------------
        // Inclusive maximum (max = 10, inclusive = true)
        // ------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(comparator, delegate, 10, true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // a value greater than the maximum must cause an exception
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (inclusive)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // ------------------------------------------------------------
        // Exclusive maximum (max = 10, inclusive = false)
        // ------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(comparator, delegate, 10, false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));

        // the maximum itself is *not* accepted when exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value == maximum (exclusive)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // a value greater than the maximum must also cause an exception
        try {
            exclusive.convert("11");
            fail("Expected IllegalArgumentException for value > maximum (exclusive)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("maximum"));
        }

        // ------------------------------------------------------------
        // Verify that the delegate was actually invoked for each conversion
        // ------------------------------------------------------------
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("11");
    }
}
