package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SDTest {

    @Test
    public void testRangeValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that simply returns the Integer value of
        // the supplied string.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("21")).thenReturn(21);

        // -----------------------------------------------------------------
        // 1. Inclusive range – value inside the range should be accepted.
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 10, true, 20, true);
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));

        // -----------------------------------------------------------------
        // 2. Exclusive minimum – the lower bound itself must be rejected.
        // -----------------------------------------------------------------
        Converter<Integer> exclusiveMin = Converters.rangeValueConverter(delegate, 10, false, 20, true);
        try {
            exclusiveMin.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages.msg.invalidValueRange(...)
            // Verify that it mentions the configured bounds.
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("10"),
                            Matchers.containsString("20"),
                            Matchers.containsString("exclusive")));
        }

        // -----------------------------------------------------------------
        // 3. Exclusive maximum – the upper bound itself must be rejected.
        // -----------------------------------------------------------------
        Converter<Integer> exclusiveMax = Converters.rangeValueConverter(delegate, 10, true, 20, false);
        try {
            exclusiveMax.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("10"),
                            Matchers.containsString("20"),
                            Matchers.containsString("exclusive")));
        }

        // -----------------------------------------------------------------
        // 4. Values outside the range (both sides) must also be rejected.
        // -----------------------------------------------------------------
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException ignored) {
        }

        try {
            inclusive.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException ignored) {
        }

        // Verify that the delegate was called exactly as we expected.
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");
        Mockito.verify(delegate).convert("9");
        Mockito.verify(delegate).convert("21");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
