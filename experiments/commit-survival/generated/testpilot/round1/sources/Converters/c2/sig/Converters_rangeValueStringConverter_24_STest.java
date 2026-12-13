package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_24_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Mock a delegate converter that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // The delegate must be able to convert the boundary strings as well as the test values
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("2")).thenReturn(2);
        Mockito.when(delegate.convert("10")).thenReturn(10); // for the exclusive upper bound test

        // Create a range converter: [3,10)  (inclusive lower, exclusive upper)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                delegate,
                "3",   // minimum value
                true, // min inclusive
                "10",  // maximum value
                false // max inclusive
        );

        // 1. Value inside the range should be converted correctly
        assertEquals(Integer.valueOf(5), rangeConverter.convert("5"));
        // 2. Value equal to the inclusive lower bound should be accepted
        assertEquals(Integer.valueOf(3), rangeConverter.convert("3"));

        // 3. Value equal to the exclusive upper bound must be rejected
        try {
            rangeConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // 4. Value below the lower bound must be rejected
        try {
            rangeConverter.convert("2");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Verify that the delegate was invoked for each conversion request
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("3");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("2");
    }
}
