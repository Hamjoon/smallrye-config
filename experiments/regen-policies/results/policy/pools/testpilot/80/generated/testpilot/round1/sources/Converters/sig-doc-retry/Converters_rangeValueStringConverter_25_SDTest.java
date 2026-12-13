package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

public class Converters_rangeValueStringConverter_25_SDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Simple integer comparator and delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;

        // -----------------------------------------------------------------
        // 1. Successful creation of a range‑validating converter
        // -----------------------------------------------------------------
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",          // minimum value
                true,          // minimum inclusive
                "20",          // maximum value
                false);        // maximum exclusive

        // -----------------------------------------------------------------
        // 2. Values that are inside the allowed range should be converted
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        // minimum is inclusive, so "10" is allowed
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // -----------------------------------------------------------------
        // 3. Values that violate the range must cause IllegalArgumentException
        // -----------------------------------------------------------------
        // maximum is exclusive → "20" must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // value below the minimum must be rejected
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("9"));
        }

        // -----------------------------------------------------------------
        // 4. Invalid minimum/maximum literals must be detected at creation time
        // -----------------------------------------------------------------
        try {
            Converters.rangeValueStringConverter(
                    comparator,
                    delegate,
                    "not-an-int", // invalid minimum literal
                    true,
                    "20",
                    true);
            fail("Expected IllegalArgumentException for invalid minimum literal");
        } catch (IllegalArgumentException e) {
            // The message should mention the offending literal
            assertThat(e.getMessage(), Matchers.containsString("not-an-int"));
        }
    }
}
