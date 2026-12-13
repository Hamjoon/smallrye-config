package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Simple delegate converter for Integer values
        Converter<Integer> intConverter = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Create a range converter: [10, 20)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                intConverter,
                "10", true,
                "20", false);

        // Value inside the range should be converted correctly
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // Minimum value is inclusive
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // Maximum value is exclusive – should throw IllegalArgumentException
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Value below the minimum – should throw IllegalArgumentException
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Invalid minimum string – the factory method itself should throw IllegalArgumentException
        try {
            Converters.rangeValueStringConverter(intConverter, "notAnInt", true, "20", true);
            fail("Expected IllegalArgumentException for invalid minimum value string");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Invalid maximum string – the factory method itself should throw IllegalArgumentException
        try {
            Converters.rangeValueStringConverter(intConverter, "10", true, "notAnInt", true);
            fail("Expected IllegalArgumentException for invalid maximum value string");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
