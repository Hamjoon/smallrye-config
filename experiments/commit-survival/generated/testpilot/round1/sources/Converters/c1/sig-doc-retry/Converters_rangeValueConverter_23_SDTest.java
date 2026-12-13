package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_SDTest {

    @Test
    public void testRangeValueConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Define a range: [10, 20)  (10 inclusive, 20 exclusive)
        int min = 10;
        int max = 20;
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                min,
                true,          // min inclusive
                max,
                false          // max exclusive
        );

        // Values inside the range should be converted successfully
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // Values outside the range must cause an IllegalArgumentException
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            // Optional: verify that the message mentions the configured bounds
            assertTrue(e.getMessage().contains("10"));
            assertTrue(e.getMessage().contains("20"));
        }

        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
            assertTrue(e.getMessage().contains("10"));
            assertTrue(e.getMessage().contains("20"));
        }
    }
}
