package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that simply returns the Integer parsed from
        // the supplied string.  The mock allows us to verify that the delegate
        // is actually invoked by the returned converter.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // Act & Assert – inclusive maximum (value == maximum is allowed)
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // value equal to the maximum is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // value above the maximum must cause an exception
        try {
            inclusive.convert("11");
            fail("Expected an IllegalArgumentException for a value above the inclusive maximum");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // -----------------------------------------------------------------
        // Act & Assert – exclusive maximum (value == maximum is rejected)
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));

        // value equal to the maximum must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected an IllegalArgumentException for a value equal to the exclusive maximum");
        } catch (Exception e) {
            assertThat(e, Matchers.instanceOf(IllegalArgumentException.class));
        }

        // -----------------------------------------------------------------
        // Verify – the delegate was called for each conversion request
        // -----------------------------------------------------------------
        Mockito.verify(delegate).convert("5");   // first call (inclusive)
        Mockito.verify(delegate).convert("10");  // second call (inclusive)
        Mockito.verify(delegate).convert("11");  // third call (inclusive, out‑of‑range)
        Mockito.verify(delegate).convert("5");   // fourth call (exclusive)
        Mockito.verify(delegate).convert("10");  // fifth call (exclusive, out‑of‑range)
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
