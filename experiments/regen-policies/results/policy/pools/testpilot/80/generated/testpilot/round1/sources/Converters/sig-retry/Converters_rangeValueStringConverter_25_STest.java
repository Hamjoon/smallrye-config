package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Comparator, Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_25_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Arrange – a simple Integer comparator and a mock delegate converter
        Comparator<Integer> comparator = Integer::compareTo;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);

        // Mock the delegate conversion for the values we will test
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("20")).thenReturn(20);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("21")).thenReturn(21);

        // The range is [10,20) – inclusive lower bound, exclusive upper bound
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimumValue
                true,   // minInclusive
                "20",   // maximumValue
                false   // maxInclusive
        );

        // Act & Assert – values inside the range are accepted
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive

        // Act & Assert – values outside the range must cause IllegalArgumentException
        try {
            rangeConverter.convert("20"); // upper bound exclusive
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            // Expected – optionally verify the message contains the configured bounds
            assertTrue(e.getMessage().contains("20"));
        }

        try {
            rangeConverter.convert("9"); // below lower bound
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("10"));
        }

        try {
            rangeConverter.convert("21"); // above upper bound
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("20"));
        }

        // Verify that the delegate was invoked for each conversion attempt.
        // The implementation calls the delegate twice for the lower‑bound value when it is inclusive,
        // so we verify that specific call accordingly.
        Mockito.verify(delegate, Mockito.times(1)).convert("15");
        Mockito.verify(delegate, Mockito.times(2)).convert("10"); // called twice by the implementation
        Mockito.verify(delegate, Mockito.times(1)).convert("20");
        Mockito.verify(delegate, Mockito.times(1)).convert("9");
        Mockito.verify(delegate, Mockito.times(1)).convert("21");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
