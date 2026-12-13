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
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // ---------- inclusive case ----------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegateInc = (Converter<Integer>) Mockito.mock(Converter.class);
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegateInc, 10, true);

        // delegate returns the exact maximum value
        Mockito.when(delegateInc.convert("10")).thenReturn(10);
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        Mockito.verify(delegateInc).convert("10");

        // ---------- exclusive case ----------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegateExc = (Converter<Integer>) Mockito.mock(Converter.class);
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegateExc, 10, false);

        // value below the maximum should be accepted
        Mockito.when(delegateExc.convert("5")).thenReturn(5);
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        Mockito.verify(delegateExc).convert("5");

        // value equal to the maximum should be rejected when exclusive
        Mockito.when(delegateExc.convert("10")).thenReturn(10);
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException because value equals the exclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the maximum value (10)
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
        Mockito.verify(delegateExc).convert("10");
    }
}
