package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_minimumValueConverter_14_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // Mock a delegate converter that simply returns the Integer parsed from the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("2")).thenReturn(2);

        // Inclusive minimum (minimum = 3, inclusive = true)
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 3, true);
        // Values greater than the minimum should pass
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // Value equal to the minimum should also pass because inclusive = true
        assertEquals(Integer.valueOf(3), inclusiveConverter.convert("3"));

        // Exclusive minimum (minimum = 3, inclusive = false)
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 3, false);
        // Values greater than the minimum should pass
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        // Value equal to the minimum should fail
        try {
            exclusiveConverter.convert("3");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // Verify that the message comes from ConfigMessages (optional sanity check)
            assertTrue(e.getMessage().contains("minimum"));
        }
        // Value less than the minimum should also fail
        try {
            exclusiveConverter.convert("2");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("minimum"));
        }
    }
}
