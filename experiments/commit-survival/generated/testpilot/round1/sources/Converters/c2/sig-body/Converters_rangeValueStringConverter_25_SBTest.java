package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Comparator, Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_25_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- arrange -------------------------------------------------------
        // Comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter that turns a String into an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // Generic answer: parse the string as an Integer
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // ----- act -----------------------------------------------------------
        // Create the range‑checking converter: [10, 20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value
                true,   // inclusive minimum
                "20",   // maximum value
                false   // exclusive maximum
        );

        // ----- assert creation side‑effects ----------------------------------
        // The delegate must have been asked to convert the min and max strings exactly once each
        Mockito.verify(delegate, Mockito.times(1)).convert("10");
        Mockito.verify(delegate, Mockito.times(1)).convert("20");

        // ----- assert normal conversions --------------------------------------
        // Value equal to the inclusive lower bound
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10"));

        // Value strictly inside the range
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));

        // ----- assert out‑of‑range behaviour ---------------------------------
        // Value equal to the exclusive upper bound should be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected – message is produced by ConfigMessages, we only need to know an exception is thrown
        }

        // Value below the lower bound
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Value above the upper bound
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- verify delegate usage for input values -------------------------
        // After the previous calls the delegate should have been invoked for each
        // input string we passed to the range converter.
        Mockito.verify(delegate, Mockito.times(1)).convert("10"); // min (creation) + conversion call = 2 total
        Mockito.verify(delegate, Mockito.times(2)).convert("15");
        Mockito.verify(delegate, Mockito.times(2)).convert("20"); // creation + conversion attempt
        Mockito.verify(delegate, Mockito.times(1)).convert("5");
        Mockito.verify(delegate, Mockito.times(1)).convert("25");
    }
}
