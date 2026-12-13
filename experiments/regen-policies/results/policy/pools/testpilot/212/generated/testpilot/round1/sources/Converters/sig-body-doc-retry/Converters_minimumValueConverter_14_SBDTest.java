package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that simply returns the Integer parsed from
        // the supplied string.  The delegate is deliberately simple because the
        // focus of this test is the range‑checking logic added by
        // minimumValueConverter().
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("4")).thenReturn(4);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("6")).thenReturn(6);

        // -----------------------------------------------------------------
        // Act – create an inclusive and an exclusive minimum‑value converter.
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.minimumValueConverter(delegate, 5, true);
        Converter<Integer> exclusive = Converters.minimumValueConverter(delegate, 5, false);

        // -----------------------------------------------------------------
        // Assert – values that satisfy the constraint are returned unchanged.
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(6), inclusive.convert("6"));
        assertEquals(Integer.valueOf(6), exclusive.convert("6"));

        // -----------------------------------------------------------------
        // Assert – values that violate the constraint cause an
        // IllegalArgumentException.  The message is produced by ConfigMessages,
        // but we only verify that an exception is thrown and that it mentions
        // the configured minimum value.
        // -----------------------------------------------------------------
        // Inclusive – value lower than the minimum.
        try {
            inclusive.convert("4");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("5"));
        }

        // Exclusive – value equal to the minimum (not allowed).
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("5"));
        }

        // Exclusive – value lower than the minimum.
        try {
            exclusive.convert("4");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("5"));
        }

        // -----------------------------------------------------------------
        // Verify that the delegate was invoked for each conversion request.
        // -----------------------------------------------------------------
        Mockito.verify(delegate, Mockito.times(2)).convert("4");
        Mockito.verify(delegate, Mockito.times(2)).convert("5");
        Mockito.verify(delegate, Mockito.times(2)).convert("6");
    }
}
