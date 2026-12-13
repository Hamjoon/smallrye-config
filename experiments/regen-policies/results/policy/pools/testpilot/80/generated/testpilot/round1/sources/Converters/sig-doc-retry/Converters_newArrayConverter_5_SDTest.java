package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_newArrayConverter_5_SDTest {

    @Test
    public void testNewArrayConverter() {
        // Simple item converter that parses an Integer, trimming whitespace.
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value.trim());
            }
        };

        // Create an array converter for Integer[].
        Converter<Integer[]> arrayConverter = Converters.newArrayConverter(intConverter, Integer[].class);

        // Normal conversion – comma‑separated values with spaces.
        Integer[] result = arrayConverter.convert("10, 20,30");
        assertArrayEquals(new Integer[] { 10, 20, 30 }, result);

        // Empty string should yield an empty array (no elements).
        Integer[] empty = arrayConverter.convert("");
        assertArrayEquals(new Integer[0], empty);

        // Null itemConverter should cause NPE.
        try {
            Converters.newArrayConverter(null, Integer[].class);
            fail("Expected NullPointerException for null itemConverter");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null array type should cause NPE.
        try {
            Converters.newArrayConverter(intConverter, null);
            fail("Expected NullPointerException for null arrayType");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
