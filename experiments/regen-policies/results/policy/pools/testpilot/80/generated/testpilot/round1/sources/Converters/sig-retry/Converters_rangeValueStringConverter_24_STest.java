package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---- Inclusive range [10,20] ----
        Converter<Integer> inclusive = Converters.rangeValueStringConverter(
                intConverter, "10", true, "20", true);

        // Values inside the range should be converted correctly
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // Values outside the range must cause IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            inclusive.convert("21");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---- Exclusive range (10,20) ----
        Converter<Integer> exclusive = Converters.rangeValueStringConverter(
                intConverter, "10", false, "20", false);

        // Values strictly inside the range should be converted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        assertEquals(Integer.valueOf(19), exclusive.convert("19"));

        // Boundary values must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
