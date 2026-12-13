package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import org.eclipse.microprofile.config.spi.Converter;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SBTest {

    @Test
    public void testMinimumValueStringConverter() {
        // Mock a delegate converter that parses an integer from a string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // ---------- Inclusive minimum (value >= 10 is allowed) ----------
        Converter<Integer> inclusiveConv = Converters.minimumValueStringConverter(delegate, "10", true);

        // Values above the minimum should be returned unchanged
        assertEquals(Integer.valueOf(15), inclusiveConv.convert("15"));

        // Value equal to the minimum should be accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConv.convert("10"));

        // Value below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConv.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured minimum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // ---------- Exclusive minimum (value > 10 is required) ----------
        Converter<Integer> exclusiveConv = Converters.minimumValueStringConverter(delegate, "10", false);

        // Values strictly greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConv.convert("11"));

        // Value equal to the minimum must now fail
        try {
            exclusiveConv.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
    }
}
