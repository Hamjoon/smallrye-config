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
        // Mock a simple delegate converter that parses strings to integers
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("20")).thenReturn(20);

        // Build a range‑checking converter: minimum 10 (inclusive), maximum 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);

        // ---- Valid value (inside the range) ---------------------------------
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // ---- Value below the minimum (should fail) ---------------------------
        try {
            rangeConverter.convert("9");
            fail("Expected an exception for a value below the minimum bound");
        } catch (Exception e) {
            // The message should contain the offending value; exact type is implementation‑specific
            assertThat(e.getMessage(), Matchers.containsString("9"));
        }

        // ---- Value equal to the exclusive maximum (should fail) -------------
        try {
            rangeConverter.convert("20");
            fail("Expected an exception for a value equal to the exclusive maximum bound");
        } catch (Exception e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // Verify that the delegate converter was invoked for each input
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("9");
        Mockito.verify(delegate).convert("20");
    }
}
