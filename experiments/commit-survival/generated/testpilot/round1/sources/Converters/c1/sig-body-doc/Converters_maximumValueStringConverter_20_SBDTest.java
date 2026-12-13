package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- happy path ----------------------------------------------------
        // Mock a delegate that converts simple integer strings.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString())).thenAnswer(invocation -> {
            String s = invocation.getArgument(0);
            switch (s) {
                case "9":
                    return 9;
                case "10":
                    return 10;
                case "11":
                    return 11;
                default:
                    throw new IllegalArgumentException("cannot convert: " + s);
            }
        });

        // Inclusive maximum: value equal to the maximum is accepted.
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);
        assertEquals(Integer.valueOf(9), inclusive.convert("9"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Exclusive maximum: value equal to the maximum is rejected.
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- error handling ------------------------------------------------
        // Mock a delegate that fails when converting the supplied maximum value.
        @SuppressWarnings("unchecked")
        Converter<Integer> badDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(badDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert max"));

        try {
            Converters.maximumValueStringConverter(badDelegate, "bad", true);
            fail("Expected IllegalArgumentException when the maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
