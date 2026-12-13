package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // Arrange – a mock delegate that parses integers
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        Comparator<Integer> comparator = Integer::compareTo;

        // Act – create the range‑checking converter (10 ≤ x < 20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",          // minimum value as String
                true,          // inclusive lower bound
                "20",          // maximum value as String
                false          // exclusive upper bound
        );

        // Verify that the delegate was used to convert the boundary strings during creation
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // 1. Value inside the range should be accepted
        Integer inside = rangeConverter.convert("15");
        assertEquals(Integer.valueOf(15), inside);
        // delegate should have been called for the actual value as well
        Mockito.verify(delegate).convert("15");

        // 2. Value equal to the inclusive lower bound should be accepted
        Integer lower = rangeConverter.convert("10");
        assertEquals(Integer.valueOf(10), lower);
        Mockito.verify(delegate).convert("10");

        // 3. Value equal to the exclusive upper bound should be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected – optionally check message contains the bound value
            assertTrue(expected.getMessage().contains("20"));
        }

        // 4. Value below the lower bound should be rejected
        try {
            rangeConverter.convert("5");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("10"));
        }

        // 5. Value above the upper bound should be rejected
        try {
            rangeConverter.convert("25");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException expected) {
            assertTrue(expected.getMessage().contains("20"));
        }
    }
}
