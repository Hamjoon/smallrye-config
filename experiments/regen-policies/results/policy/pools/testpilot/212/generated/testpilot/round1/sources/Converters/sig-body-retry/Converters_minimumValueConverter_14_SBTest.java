package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import static org.mockito.ArgumentMatchers.anyString;

public class Converters_minimumValueConverter_14_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Delegate converter that parses an Integer from a String
        Converter<Integer> delegate = (String s) -> Integer.valueOf(s);

        // Create a minimum‑value converter with minimum = 10, inclusive = true
        Converter<Integer> minConverter = Converters.minimumValueConverter(delegate, 10, true);

        // Values equal to or greater than the minimum should be converted successfully
        assertEquals(Integer.valueOf(10), minConverter.convert("10"));
        assertEquals(Integer.valueOf(25), minConverter.convert("25"));

        // A value below the minimum must cause an IllegalArgumentException with the correct message
        try {
            minConverter.convert("9");
            fail("Expected IllegalArgumentException because the value is below the minimum");
        } catch (IllegalArgumentException e) {
            String expectedMessage = ConfigMessages.msg.minimumValueNotMet("9", 10, true);
            assertThat(e.getMessage(), Matchers.equalTo(expectedMessage));
        }

        // Verify that the delegate converter is still used for parsing (Mockito mock)
        @SuppressWarnings("unchecked")
        Converter<Integer> mockDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(mockDelegate.convert(anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0, String.class)));

        Converter<Integer> mockMinConverter = Converters.minimumValueConverter(mockDelegate, 5, false);
        // Value above the minimum (exclusive) – should succeed and delegate should be invoked
        assertEquals(Integer.valueOf(6), mockMinConverter.convert("6"));
        Mockito.verify(mockDelegate).convert("6");

        // Value equal to the minimum (exclusive) – should fail
        try {
            mockMinConverter.convert("5");
            fail("Expected IllegalArgumentException because the value equals the exclusive minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.minimumValueNotMet("5", 5, false);
            assertThat(e.getMessage(), Matchers.equalTo(expectedMsg));
        }
    }
}
