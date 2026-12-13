package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_minimumValueStringConverter_16_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // -----------------------------------------------------------------
        // 1. Normal behaviour – delegate converts strings to Integer and the
        //    returned converter enforces the minimum value (inclusive = true)
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) mock(Converter.class);
        // delegate simply parses the string as an Integer
        when(delegate.convert(anyString())).thenAnswer(invocation ->
                Integer.valueOf(invocation.getArgument(0, String.class)));

        // Build the range‑checking converter with minimum = "10", inclusive = true
        Converter<Integer> rangeConverter = Converters.minimumValueStringConverter(delegate, "10", true);

        // Value greater than the minimum should be returned unchanged
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // Value equal to the minimum should be accepted because inclusive = true
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // Value below the minimum must cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message is produced by ConfigMessages – we only verify that it mentions the minimum
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // -----------------------------------------------------------------
        // 2. Verify that the method propagates conversion errors of the
        //    supplied minimum value string.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) mock(Converter.class);
        // Simulate a failure when converting the supplied minimum value
        when(badDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot parse"));

        try {
            Converters.minimumValueStringConverter(badDelegate, "bad", false);
            fail("Expected IllegalArgumentException when the delegate cannot convert the minimum value");
        } catch (IllegalArgumentException e) {
            // The original exception message should be preserved
            assertEquals("cannot parse", e.getMessage());
        }

        // -----------------------------------------------------------------
        // 3. Verify that the delegate is actually used for the conversion of
        //    non‑minimum values (Mockito verification)
        // -----------------------------------------------------------------
        // Reset interactions on the first delegate
        reset(delegate);
        // Convert a value that is above the minimum
        rangeConverter.convert("20");
        // The delegate should have been called exactly once with the same argument
        verify(delegate, times(1)).convert("20");
    }
}
