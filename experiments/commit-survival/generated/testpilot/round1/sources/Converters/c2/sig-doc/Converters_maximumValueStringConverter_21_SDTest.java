package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_maximumValueStringConverter_21_SDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- Setup a simple Integer delegate converter -----
        Converter<Integer> intDelegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> naturalOrder = Integer::compareTo;

        // ----- 1. Inclusive maximum (max = 10) -----
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", true);

        // value below max
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value equal to max (inclusive)
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value above max should raise the configured ConfigMessages exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected an exception because the value exceeds the inclusive maximum");
        } catch (RuntimeException e) {
            // The exact type is a ConfigException produced by ConfigMessages.msg.invalidValue(...)
            // Verify that the message contains the offending value and the maximum.
            String msg = e.getMessage();
            assertTrue(msg.contains("11"));
            assertTrue(msg.contains("10"));
        }

        // ----- 2. Exclusive maximum (max = 10, inclusive = false) -----
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder, intDelegate, "10", false);

        // value below max
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));

        // value equal to max should now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected an exception because the value equals the exclusive maximum");
        } catch (RuntimeException e) {
            String msg = e.getMessage();
            assertTrue(msg.contains("10"));
            assertTrue(msg.contains("10"));
        }

        // ----- 3. Invalid maximum value string should cause IllegalArgumentException at creation time -----
        try {
            Converters.maximumValueStringConverter(
                    naturalOrder, intDelegate, "not-a-number", true);
            fail("Expected IllegalArgumentException because the maximum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected path – the message should mention the failure to convert the maximum value
            assertTrue(expected.getMessage().contains("not-a-number"));
        }
    }
}
