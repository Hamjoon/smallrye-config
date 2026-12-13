package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;

public class Converters_minimumValueConverter_14_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // Create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("3")).thenReturn(3);

        // ---------- Inclusive minimum (minimum = 5, inclusive = true) ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 5, true);

        // Value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // Value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Verify that the delegate was invoked for the two successful conversions
        Mockito.verify(delegate, Mockito.times(2)).convert(Mockito.anyString());

        // ---------- Exclusive minimum (minimum = 5, inclusive = false) ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 5, false);

        // Value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), exclusiveConverter.convert("10"));

        // Value equal to the minimum should be rejected
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // Expected exception – optionally check the message contains hint about minimum
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // Value less than the minimum should also be rejected
        try {
            exclusiveConverter.convert("3");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // Expected exception
        }
    }
}
