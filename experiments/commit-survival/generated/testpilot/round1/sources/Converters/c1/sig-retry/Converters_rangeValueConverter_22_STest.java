package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import static org.mockito.Mockito.times;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_STest {

    @Test
    public void testRangeValueConverter() {
        // A simple delegate that parses an integer from a String.
        Converter<Integer> realDelegate = Integer::valueOf;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.spy(realDelegate);

        // ---- inclusive lower bound, exclusive upper bound ----
        // min = 10 (inclusive), max = 20 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(delegate, 10, true, 20, false);

        // value strictly inside the range
        Integer inside = rangeConverter.convert("15");
        assertEquals(Integer.valueOf(15), inside);
        Mockito.verify(delegate).convert("15");

        // value equal to the inclusive lower bound
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));
        Mockito.verify(delegate).convert("10");

        // value equal to the exclusive upper bound → should fail
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive max");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value below the lower bound → should fail
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below min");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---- exclusive lower bound, inclusive upper bound ----
        // min = 10 (exclusive), max = 20 (inclusive)
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueConverter(delegate, 10, false, 20, true);

        // value equal to the exclusive lower bound → should fail
        try {
            exclusiveMinConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive min");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value equal to the inclusive upper bound
        assertEquals(Integer.valueOf(20), exclusiveMinConverter.convert("20"));
        // The delegate should have been called twice for the string "20":
        // once in the failing call above (delegate runs before the range check)
        // and once in the successful call just performed.
        Mockito.verify(delegate, times(2)).convert("20");
    }
}
