package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;
import org.mockito.stubbing.Answer;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Mock a simple Integer converter that just parses the string.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString())).thenAnswer((Answer<Integer>) invocation -> {
            String arg = invocation.getArgument(0);
            return Integer.valueOf(arg);
        });

        // ---------- Inclusive maximum (max = 10, inclusive = true) ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", true);

        // Values below the maximum should be accepted.
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // Value equal to the maximum should be accepted because inclusive = true.
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value above the maximum must cause an IllegalArgumentException.
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // Expected exception – optionally verify the message contains the max value.
            assertTrue(expected.getMessage().contains("10"));
        }

        // ---------- Exclusive maximum (max = 10, inclusive = false) ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", false);

        // Values below the maximum should be accepted.
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));

        // Value equal to the maximum must now fail because inclusive = false.
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // Expected exception – optionally verify the message contains the max value.
            assertTrue(expected.getMessage().contains("10"));
        }

        // Verify that the delegate was used to convert the maximum value during construction.
        // (At least one call with the literal "10" must have happened.)
        Mockito.verify(delegate, Mockito.atLeastOnce()).convert("10");
    }
}
