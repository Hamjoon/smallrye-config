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

public class Converters_rangeValueStringConverter_24_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Create a mock delegate converter for Integer values
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) mock(Converter.class);

        // Define behaviour of the delegate for the specific strings used for bounds
        when(delegate.convert("10")).thenReturn(10);
        when(delegate.convert("20")).thenReturn(20);
        // For any other string, fall back to normal Integer parsing
        when(delegate.convert(Mockito.anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return Integer.valueOf(arg);
        });

        // Build the range‑validating converter: [10, 20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "10", true,   // minimum = 10 inclusive
                "20", false   // maximum = 20 exclusive
        );

        // Verify that the delegate was used to convert the bound strings during construction
        verify(delegate).convert("10");
        verify(delegate).convert("20");

        // Values inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // inclusive lower bound

        // Value equal to the exclusive upper bound must fail
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages.rangeValueError
            String expectedMsg = ConfigMessages.msg("rangeValueError", "20", "10", true, "20", false).get();
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // Value below the lower bound must also fail
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg("rangeValueError", "5", "10", true, "20", false).get();
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // Value above the upper bound must fail
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg("rangeValueError", "25", "10", true, "20", false).get();
            assertThat(e.getMessage(), containsString(expectedMsg));
        }
    }
}
