package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;   // <-- correct import for the Converter interface
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- Arrange -------------------------------------------------------
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter that simply returns the Integer parsed from the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // Inclusive maximum (max = 10, inclusive = true)
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, 10, true);

        // Exclusive maximum (max = 10, inclusive = false)
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, 10, false);

        // ----- Act & Assert ---------------------------------------------------
        // Values below the maximum are accepted for both converters
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        Mockito.verify(delegate, Mockito.times(2)).convert("5");

        // Value equal to the maximum is accepted only when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // The exclusive converter also calls the delegate before throwing the exception,
        // so the delegate should have been invoked twice for the value "10".
        Mockito.verify(delegate, Mockito.times(2)).convert("10");

        // Value equal to the maximum must be rejected when inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Values greater than the maximum are always rejected
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Verify that the delegate was invoked for the values that reached the range check
        // "10" has already been verified above (2 invocations). Now verify the two invocations for "11".
        Mockito.verify(delegate, Mockito.times(2)).convert("11");
    }
}
