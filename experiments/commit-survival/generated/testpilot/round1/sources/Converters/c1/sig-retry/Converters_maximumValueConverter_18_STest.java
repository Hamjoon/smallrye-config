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
        // Arrange – a mock delegate that simply returns the Integer value it receives as a string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("6")).thenReturn(6);

        // Inclusive maximum (value == maximum is allowed)
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 5, true);
        assertEquals(Integer.valueOf(3), inclusive.convert("3"));
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        try {
            inclusive.convert("6");
            fail("Expected IllegalArgumentException for value greater than inclusive maximum");
        } catch (IllegalArgumentException e) {
            // Expected – message comes from ConfigMessages
            assertTrue(e.getMessage().contains(ConfigMessages.msg.maximumValueExceeded(5).get()));
        }

        // Exclusive maximum (value == maximum is NOT allowed)
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 5, false);
        assertEquals(Integer.valueOf(3), exclusive.convert("3"));
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // Expected – message comes from ConfigMessages
            assertTrue(e.getMessage().contains(ConfigMessages.msg.maximumValueExceeded(5).get()));
        }
        try {
            exclusive.convert("6");
            fail("Expected IllegalArgumentException for value greater than exclusive maximum");
        } catch (IllegalArgumentException e) {
            // Expected
        }

        // Verify that the delegate was invoked exactly the number of times we called convert()
        // (inclusive: 3 calls, exclusive: 3 calls = 6 total)
        Mockito.verify(delegate, Mockito.times(6)).convert(Mockito.anyString());
    }
}
