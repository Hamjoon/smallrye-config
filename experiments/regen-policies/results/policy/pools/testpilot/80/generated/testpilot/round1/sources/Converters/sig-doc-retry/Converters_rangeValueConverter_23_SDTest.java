package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_SDTest {

    @Test
    public void testRangeValueConverter() {
        // Simple natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;
        // Delegate converter that parses a String into an Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---- Scenario 1: minimum inclusive, maximum exclusive ----
        // Allowed range: [10, 20)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                true,             // min inclusive
                20,               // maximum value
                false);           // max exclusive

        // Value inside the range should be converted correctly
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // Minimum value is inclusive – should succeed
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // Maximum value is exclusive – should fail
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum (20)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // Value below the minimum should fail
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below minimum (5)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("5"));
        }

        // ---- Scenario 2: minimum exclusive, maximum inclusive ----
        // Allowed range: (10, 20]
        Converter<Integer> rangeConverter2 = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                false,            // min exclusive
                20,               // maximum value
                true);            // max inclusive

        // Minimum value is exclusive – should fail
        try {
            rangeConverter2.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum (10)");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // Maximum value is inclusive – should succeed
        assertEquals(Integer.valueOf(20), rangeConverter2.convert("20"));
    }
}
