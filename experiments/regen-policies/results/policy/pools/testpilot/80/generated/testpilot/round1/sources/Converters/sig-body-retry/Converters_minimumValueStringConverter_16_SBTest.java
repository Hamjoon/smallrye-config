package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.*;

public class Converters_minimumValueStringConverter_16_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // Mock a delegate converter that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) mock(Converter.class);
        when(delegate.convert(anyString())).thenAnswer(invocation -> {
            String arg = invocation.getArgument(0);
            return Integer.valueOf(arg);
        });

        // Inclusive minimum (>= 10)
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "10", true);

        // Values equal to or greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));

        // Values below the minimum should cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Exclusive minimum (> 10)
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "10", false);

        // Values greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        assertEquals(Integer.valueOf(20), exclusive.convert("20"));

        // Value equal to the minimum should be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Verify that the delegate's convert method was used for the original string arguments
        verify(delegate, atLeastOnce()).convert("10");
        verify(delegate, atLeastOnce()).convert("9");
        verify(delegate, atLeastOnce()).convert("11");
    }
}
