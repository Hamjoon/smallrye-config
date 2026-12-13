package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueConverter_14_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Inclusive minimum (value >= 10 is allowed) ----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 10, true);

        // value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));
        // value lower than the minimum should cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---- Exclusive minimum (value > 10 is allowed) ----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 10, false);

        // value equal to the minimum should be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
        // value lower than the minimum should be rejected
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
