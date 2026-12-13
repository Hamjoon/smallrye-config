package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_STest {

    @Test
    public void testRangeValueConverter() {
        // Comparator for Integer
        Comparator<Integer> intComparator = Integer::compareTo;

        // Simple delegate that converts a String to Integer
        Converter<Integer> stringToInt = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Create a range converter: [10, 20)  (min inclusive, max exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                intComparator,
                stringToInt,
                10,          // minimum value
                true,        // min inclusive
                20,          // maximum value
                false        // max inclusive
        );

        // Values inside the range should be converted correctly
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // Value equal to the exclusive upper bound must cause an exception
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            // expected – message is not asserted to keep the test robust against localisation
        }

        // Value below the lower bound must cause an exception
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the lower bound");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Now test a range where the lower bound is exclusive: (10, 20]
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueConverter(
                intComparator,
                stringToInt,
                10,          // minimum value
                false,       // min NOT inclusive
                20,          // maximum value
                true         // max inclusive
        );

        // Value equal to the lower bound must now fail
        try {
            exclusiveMinConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException e) {
            // expected
        }

        // Value just above the lower bound should succeed
        assertEquals(Integer.valueOf(11), exclusiveMinConverter.convert("11"));
        // Upper bound is inclusive, so 20 should be accepted
        assertEquals(Integer.valueOf(20), exclusiveMinConverter.convert("20"));
    }
}
