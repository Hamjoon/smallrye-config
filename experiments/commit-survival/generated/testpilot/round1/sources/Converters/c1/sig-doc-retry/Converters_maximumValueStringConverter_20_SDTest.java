package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- 1. Normal delegate that parses integers -----
        @SuppressWarnings("unchecked")
        Converter<Integer> intDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(intDelegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf((String) invocation.getArgument(0)));

        // non‑inclusive maximum = 10
        Converter<Integer> maxExclusive = Converters.maximumValueStringConverter(intDelegate, "10", false);

        // value below maximum should succeed
        assertEquals(Integer.valueOf(5), maxExclusive.convert("5"));

        // value equal to maximum should fail when exclusive
        try {
            maxExclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // expected – message should contain the maximum value
            assertTrue(e.getMessage().contains("10"));
        }

        // inclusive maximum = 10
        Converter<Integer> maxInclusive = Converters.maximumValueStringConverter(intDelegate, "10", true);
        // value equal to maximum should now succeed
        assertEquals(Integer.valueOf(10), maxInclusive.convert("10"));

        // ----- 2. Delegate that cannot convert the supplied maximum value -----
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        // Simulate conversion failure for the maximum value string "abc"
        Mockito.when(badDelegate.convert("abc"))
                .thenThrow(new IllegalArgumentException("cannot convert maximum"));

        try {
            Converters.maximumValueStringConverter(badDelegate, "abc", true);
            fail("Expected IllegalArgumentException because the maximum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // expected – the cause/message should indicate the problem with the maximum value
            assertTrue(e.getMessage().contains("abc"));
        }
    }
}
