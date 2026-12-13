package io.smallrye.config;

import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_SBTest {

    /**
     * Minimal replacement for {@code io.smallrye.config.spi.Converter} used in the test.
     */
    public interface Converter<T> {
        T convert(String value);
    }

    @Test
    public void testMaximumValueConverter() {
        // Arrange – a simple Integer comparator and a mock delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // The delegate will simply parse the string to an Integer
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);

        // The maximum value we want to enforce
        Integer max = 10;

        // ---- Inclusive mode -------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(comparator, delegate, max, true);

        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));

        // The maximum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Values above the maximum must cause an IllegalArgumentException
        try {
            inclusive.convert("15");
            fail("Expected IllegalArgumentException for value above the inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---- Exclusive mode -------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(comparator, delegate, max, false);

        // Values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));

        // The maximum itself is rejected when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Values above the maximum are also rejected
        try {
            exclusive.convert("15");
            fail("Expected IllegalArgumentException for value above the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that the delegate was invoked for each distinct input
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("15");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
