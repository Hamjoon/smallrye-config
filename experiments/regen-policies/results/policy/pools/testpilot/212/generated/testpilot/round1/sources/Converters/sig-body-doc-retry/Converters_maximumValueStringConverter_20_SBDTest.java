package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_20_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusive = Converters.maximumValueStringConverter(delegate, "10", true);
        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // The maximum itself is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // Values above the maximum must cause an IllegalArgumentException
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusive = Converters.maximumValueStringConverter(delegate, "10", false);
        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        // The maximum itself is NOT accepted when inclusive = false
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Invalid maximum value ----------
        // If the supplied maximum string cannot be converted, the factory method must throw
        try {
            Converters.maximumValueStringConverter(delegate, "notANumber", true);
            fail("Expected IllegalArgumentException for invalid maximum value string");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
