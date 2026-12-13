package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;

import static org.junit.Assert.*;

public class Converters_newArrayConverter_5_STest {

    @Test
    public void testNewArrayConverter() {
        // --- happy path: convert a comma‑separated String to an Integer[] array ---
        Converter<Integer[]> intArrayConverter = Converters.newArrayConverter(
                (String s) -> Integer.valueOf(s.trim()), // simple item converter
                Integer[].class);

        Integer[] expected = new Integer[] { 10, 20, 30 };
        Integer[] actual = intArrayConverter.convert("10, 20,30");
        assertArrayEquals("The converted array should match the expected values", expected, actual);

        // --- error path: the supplied array type is not an array class ---
        try {
            Converters.newArrayConverter(
                    (String s) -> s,          // dummy item converter
                    String.class);            // not an array type
            fail("Expected IllegalArgumentException when a non‑array class is supplied");
        } catch (IllegalArgumentException expectedException) {
            // expected – the method should reject non‑array types
            assertNotNull(expectedException.getMessage());
        }
    }
}
