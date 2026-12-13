package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_newArrayConverter_5_STest {

    @Test
    public void testNewArrayConverter() {
        // Item converter that trims the input and parses an Integer
        Converter<Integer> itemConverter = s -> Integer.valueOf(s.trim());

        // Create an array converter for Integer[]
        Converter<Integer[]> arrayConverter = Converters.newArrayConverter(itemConverter, Integer[].class);

        // Normal conversion
        Integer[] expected = new Integer[] { 1, 2, 3 };
        Integer[] actual = arrayConverter.convert("1, 2,3");
        assertArrayEquals("Array conversion should produce the expected Integer values", expected, actual);

        // Empty string should yield an empty array (not null)
        Integer[] empty = arrayConverter.convert("");
        assertNotNull("Empty conversion should not return null", empty);
        assertEquals("Empty conversion should return an array of length 0", 0, empty.length);

        // Passing a non‑array class should result in IllegalArgumentException
        try {
            Converters.newArrayConverter(itemConverter, String.class);
            fail("Expected IllegalArgumentException when arrayType is not an array class");
        } catch (IllegalArgumentException expectedException) {
            // Expected path
        }
    }
}
