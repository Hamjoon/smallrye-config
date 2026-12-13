package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // --------------------------------------------------------------------
        // Arrange – a mock delegate that simply returns the Integer parsed from the
        // supplied string.  The mock allows us to verify that the delegate is
        // actually invoked by the range‑checking wrapper.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        Mockito.when(delegate.convert("25")).thenReturn(25);

        // --------------------------------------------------------------------
        // Act & Assert – inclusive range (10 ≤ x ≤ 20)
        // --------------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 10, true, 20, true);
        assertEquals(Integer.valueOf(15), inclusive.convert("15")); // inside range
        assertEquals(Integer.valueOf(10), inclusive.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(20), inclusive.convert("20")); // upper bound inclusive

        // Verify that the delegate was called for each conversion
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // --------------------------------------------------------------------
        // Act & Assert – exclusive range (10 < x < 20)
        // --------------------------------------------------------------------
        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate, 10, false, 20, false);
        assertEquals(Integer.valueOf(15), exclusive.convert("15")); // inside range

        // lower bound (10) must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value below exclusive lower bound");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages; we only assert that it mentions the offending value.
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // upper bound (20) must be rejected
        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for value above exclusive upper bound");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // --------------------------------------------------------------------
        // Additional sanity check – value far outside the range
        // --------------------------------------------------------------------
        try {
            exclusive.convert("25");
            fail("Expected IllegalArgumentException for value far outside the range");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("25"));
        }

        // Verify that the delegate was invoked for the exclusive checks as well
        Mockito.verify(delegate).convert("25");
    }
}
