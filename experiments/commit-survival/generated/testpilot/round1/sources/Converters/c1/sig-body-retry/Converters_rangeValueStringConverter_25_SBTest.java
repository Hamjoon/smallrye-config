package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Comparator, Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_25_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock a delegate Converter<Integer> that simply parses the string as an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Build the range converter: [10, 20)
        Converter<Integer> rangeConverter = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value
                true,   // inclusive lower bound
                "20",   // maximum value
                false   // exclusive upper bound
        );

        // The delegate must have been used to convert the min and max strings during creation
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // Values inside the range should be converted correctly
        assertEquals(Integer.valueOf(10), rangeConverter.convert("10")); // lower bound inclusive
        assertEquals(Integer.valueOf(15), rangeConverter.convert("15")); // interior value

        // Value equal to the exclusive upper bound must be rejected
        try {
            rangeConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Value below the lower bound must be rejected
        try {
            rangeConverter.convert("9");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
