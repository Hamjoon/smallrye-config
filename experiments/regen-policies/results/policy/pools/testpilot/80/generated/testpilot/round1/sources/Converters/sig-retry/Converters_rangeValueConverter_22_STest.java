package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_STest {

    @Test
    public void testRangeValueConverter() {
        // Mock a delegate converter that simply parses an Integer from a String
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        Mockito.when(delegate.convert("9")).thenReturn(9);

        // Create a range converter: [10, 20)  (10 inclusive, 20 exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);

        // ---- Values inside the range should be returned unchanged ----
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // ---- Values outside the range should cause IllegalArgumentException ----
        // value 20 (upper bound, exclusive)
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.rangeValueOutOfBounds(10, true, 20, false, 20);
            assertEquals(expectedMsg, e.getMessage());
        }

        // value 9 (below lower bound)
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.rangeValueOutOfBounds(10, true, 20, false, 9);
            assertEquals(expectedMsg, e.getMessage());
        }

        // Verify that the delegate was invoked for each conversion attempt
        Mockito.verify(delegate).convert("15");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");
        Mockito.verify(delegate).convert("9");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
