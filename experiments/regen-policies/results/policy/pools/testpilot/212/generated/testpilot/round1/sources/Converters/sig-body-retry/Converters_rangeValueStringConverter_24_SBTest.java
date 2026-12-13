package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.ConfigException;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_SBTest {

    // Simple delegate that parses an Integer from a String.
    static class IntegerStringConverter implements Converter<Integer> {
        @Override
        public Integer convert(String value) {
            return Integer.valueOf(value);
        }
    }

    @Test
    public void testRangeValueStringConverter() {
        // Create a spy around the delegate so we can verify that the delegate is used for the
        // min / max conversion at construction time.
        IntegerStringConverter realDelegate = new IntegerStringConverter();
        @SuppressWarnings("unchecked")
        Converter<Integer> delegateSpy = Mockito.spy(realDelegate);

        // Build a converter with a closed lower bound (inclusive) and an open upper bound (exclusive).
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegateSpy,
                "10",   // minimum value as String
                true,   // min inclusive
                "20",   // maximum value as String
                false   // max exclusive
        );

        // Verify that the delegate was asked to convert the min and max strings exactly once each.
        Mockito.verify(delegateSpy, Mockito.times(1)).convert("10");
        Mockito.verify(delegateSpy, Mockito.times(1)).convert("20");

        // Values inside the range should be converted successfully.
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // inclusive lower bound

        // Value equal to the exclusive upper bound must fail.
        try {
            rangeConverter.convert("20");
            fail("Expected ConfigException because 20 is outside the exclusive upper bound");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("20"));
        }

        // Value below the lower bound must also fail.
        try {
            rangeConverter.convert("9");
            fail("Expected ConfigException because 9 is below the inclusive lower bound");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("9"));
        }

        // Build another converter where the lower bound is exclusive.
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueStringConverter(
                delegateSpy,
                "10",   // minimum value as String
                false,  // min exclusive
                "30",   // maximum value as String
                true    // max inclusive
        );

        // 10 should now be rejected, 30 accepted.
        try {
            exclusiveMinConverter.convert("10");
            fail("Expected ConfigException because 10 is outside the exclusive lower bound");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
        assertEquals(Integer.valueOf(30), exclusiveMinConverter.convert("30"));
    }
}
