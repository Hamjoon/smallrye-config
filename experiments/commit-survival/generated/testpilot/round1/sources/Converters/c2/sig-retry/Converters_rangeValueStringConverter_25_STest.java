package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.mockito.Mockito.*;

public class Converters_rangeValueStringConverter_25_STest {

    @Test
    public void testRangeValueStringConverter() {
        // Arrange – a comparator for Integer and a delegating Converter that parses the string
        Comparator<Integer> comparator = Integer::compareTo;
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = mock(Converter.class);
        // The mock delegate simply parses the string to an Integer
        when(delegate.convert(anyString())).thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Define a range: [10, 20)  (inclusive lower bound, exclusive upper bound)
        String minimum = "10";
        boolean minInclusive = true;
        String maximum = "20";
        boolean maxInclusive = false;

        // Act – create the range‑checking converter
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                minimum,
                minInclusive,
                maximum,
                maxInclusive
        );

        // Assert – values inside the range are accepted and correctly converted
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15"));
        assertEquals(Integer.valueOf(19), rangeConverter.convert("19")); // just below upper bound

        // Verify that the delegate was actually invoked for a valid conversion
        verify(delegate, times(3)).convert(anyString());

        // Assert – values outside the range must cause IllegalArgumentException
        try {
            rangeConverter.convert("9"); // below lower bound
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            rangeConverter.convert("20"); // equal to upper bound but exclusive
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Also test the exclusive lower bound scenario by recreating the converter with minInclusive = false
        Converter<Integer> exclusiveMinConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                minimum,
                false,          // exclusive lower bound
                maximum,
                maxInclusive
        );

        try {
            exclusiveMinConverter.convert("10"); // should now be rejected
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // A value just above the exclusive minimum must be accepted
        assertEquals(Integer.valueOf(11), exclusiveMinConverter.convert("11"));
    }
}
