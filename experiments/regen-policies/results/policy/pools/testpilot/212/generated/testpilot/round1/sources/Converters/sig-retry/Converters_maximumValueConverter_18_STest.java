package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_maximumValueConverter_18_STest {

    // Simple concrete Converter used for spying
    private static class IntegerConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testMaximumValueConverter() {
        // Create a spy of a real delegate so we can verify delegation
        Converter<Integer> delegate = Mockito.spy(new IntegerConverter());

        // Inclusive maximum = 10
        Converter<Integer> inclusive = Converters.maximumValueConverter(delegate, 10, true);
        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // Value equal to the maximum is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // Verify delegate was called for the accepted values
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");

        // Value above the maximum should cause an IllegalArgumentException
        try {
            inclusive.convert("15");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured maximum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // Exclusive maximum = 10
        Converter<Integer> exclusive = Converters.maximumValueConverter(delegate, 10, false);
        // Value below the maximum is still accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        Mockito.verify(delegate).convert("5");

        // Value equal to the maximum must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // Ensure no extra interactions with the delegate beyond what we expect
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
