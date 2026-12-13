package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_24_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // Mock a delegate converter that parses an integer from its string argument
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Create a range‑validating converter: [10,20)  (inclusive lower, exclusive upper)
        Converter<Integer> rangeInclusiveLower = Converters.rangeValueStringConverter(
                delegate, "10", true, "20", false);

        // Values inside the range should be converted normally
        assertEquals(Integer.valueOf(15), rangeInclusiveLower.convert("15"));
        // Lower bound is inclusive
        assertEquals(Integer.valueOf(10), rangeInclusiveLower.convert("10"));

        // Upper bound is exclusive – equal to the bound must fail
        try {
            rangeInclusiveLower.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Values below the lower bound must also fail
        try {
            rangeInclusiveLower.convert("5");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Create another range‑validating converter: (10,20]  (exclusive lower, inclusive upper)
        Converter<Integer> rangeInclusiveUpper = Converters.rangeValueStringConverter(
                delegate, "10", false, "20", true);

        // Lower bound is exclusive – equal to the bound must fail
        try {
            rangeInclusiveUpper.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Upper bound is inclusive – equal to the bound must succeed
        assertEquals(Integer.valueOf(20), rangeInclusiveUpper.convert("20"));
    }
}
