package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_STest {

    @Test
    public void testRangeValueConverter() {
        // Arrange: a simple Integer converter and natural order comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // Create a range converter: [10, 20)  (10 inclusive, 20 exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,          // minimum value
                true,        // min inclusive
                20,          // maximum value
                false        // max inclusive
        );

        // Act & Assert: values inside the range are accepted
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // min inclusive
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(19), rangeConverter.convert("19"));

        // Act & Assert: value equal to the exclusive upper bound must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be less than"));
        }

        // Act & Assert: value below the minimum must be rejected
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be greater than"));
        }

        // Additional scenario: make both bounds exclusive and verify behaviour
        Converter<Integer> exclusiveRangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,          // minimum value
                false,       // min exclusive
                20,          // maximum value
                false        // max exclusive
        );

        // 10 and 20 should now be rejected
        try {
            exclusiveRangeConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be greater than"));
        }

        try {
            exclusiveRangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("must be less than"));
        }

        // A value strictly inside the exclusive range is still accepted
        assertEquals(Integer.valueOf(15), exclusiveRangeConverter.convert("15"));
    }
}
