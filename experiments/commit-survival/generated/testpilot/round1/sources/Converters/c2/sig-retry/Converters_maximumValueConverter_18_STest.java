package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_STest {

    @Test
    public void testMaximumValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate converter that simply returns the Integer
        // value parsed from the supplied string.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // -----------------------------------------------------------------
        // Inclusive mode – the maximum value itself is allowed.
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);

        // value below the maximum – should succeed
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // value equal to the maximum – should also succeed
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // verify that the delegate was actually invoked
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");

        // value above the maximum – should throw IllegalArgumentException
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message is produced by ConfigMessages – we only check that it mentions the maximum
            assertTrue(e.getMessage().contains("maximum"));
        }

        // -----------------------------------------------------------------
        // Exclusive mode – the maximum value itself is NOT allowed.
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);

        // value below the maximum – should succeed
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));
        // value equal to the maximum – should fail
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("maximum"));
        }

        // Verify that the delegate was called for the exclusive cases as well
        Mockito.verify(delegate).convert("9");
        Mockito.verify(delegate).convert("10");
    }
}
