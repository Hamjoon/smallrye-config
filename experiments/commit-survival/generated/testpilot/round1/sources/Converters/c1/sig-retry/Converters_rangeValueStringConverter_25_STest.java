package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigException;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_rangeValueStringConverter_25_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // Simple delegate that parses an Integer from a String
        Converter<Integer> delegate = Integer::valueOf;

        // Create a converter that accepts values >= 10 (inclusive) and < 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value
                true,   // min inclusive
                "20",   // maximum value
                false   // max inclusive
        );

        // Values inside the range should be converted correctly
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // min inclusive

        // Values outside the range must cause a ConfigException with a range‑related message
        try {
            rangeConverter.convert("20"); // max is exclusive, so this is out of range
            fail("Expected ConfigException for value out of range");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("range"));
        }

        try {
            rangeConverter.convert("9"); // below minimum
            fail("Expected ConfigException for value below minimum");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("range"));
        }
    }
}
