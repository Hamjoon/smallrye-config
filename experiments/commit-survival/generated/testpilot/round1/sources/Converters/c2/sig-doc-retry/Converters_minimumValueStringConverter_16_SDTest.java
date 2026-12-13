package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_SDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // A simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive minimum (>= 8) ----------
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(delegate, "8", true);

        // values above the minimum are accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // the minimum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(8), inclusive.convert("8"));

        // value below the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("5");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected – message contains the offending value and the configured minimum
            assertTrue(e.getMessage().contains("5"));
            assertTrue(e.getMessage().contains("8"));
        }

        // ---------- Exclusive minimum (> 8) ----------
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(delegate, "8", false);

        // values strictly greater than the minimum are accepted
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // the minimum itself must be rejected when exclusive = false
        try {
            exclusive.convert("8");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // expected
            assertTrue(e.getMessage().contains("8"));
            assertTrue(e.getMessage().contains("8"));
        }

        // ---------- Invalid minimum value (cannot be converted) ----------
        try {
            // this should fail while creating the wrapping converter because "notANumber"
            // cannot be converted to Integer by the delegate
            Converters.minimumValueStringConverter(delegate, "notANumber", true);
            fail("Expected IllegalArgumentException when the supplied minimum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The message should contain the offending minimum value
            assertTrue(e.getMessage().contains("notANumber"));
        }
    }
}
