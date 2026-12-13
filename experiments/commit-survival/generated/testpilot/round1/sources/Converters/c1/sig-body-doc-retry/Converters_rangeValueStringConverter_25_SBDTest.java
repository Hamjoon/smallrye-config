package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.junit.Assert.assertThrows;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueStringConverter(Comparator, Converter, String, boolean, String, boolean)}.
 */
public class Converters_rangeValueStringConverter_25_SBDTest {

    @Test
    public void testRangeValueStringConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate that converts any numeric string to Integer
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
               .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        Comparator<Integer> comparator = Integer::compare;

        // -----------------------------------------------------------------
        // Act – create an inclusive range converter for the interval [10,20]
        // -----------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10", true,   // minimum value, inclusive
                "20", true    // maximum value, inclusive
        );

        // -----------------------------------------------------------------
        // Verify – the delegate was used to parse the bounds during creation
        // -----------------------------------------------------------------
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("20");

        // -----------------------------------------------------------------
        // Assert – values inside the inclusive range are accepted
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // -----------------------------------------------------------------
        // Assert – values outside the inclusive range cause IllegalArgumentException
        // -----------------------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> inclusive.convert("5"));
        assertThrows(IllegalArgumentException.class, () -> inclusive.convert("25"));

        // -----------------------------------------------------------------
        // Act – create an exclusive range converter for the interval (10,20)
        // -----------------------------------------------------------------
        Converter<Integer> exclusive = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10", false,  // minimum value, exclusive
                "20", false   // maximum value, exclusive
        );

        // -----------------------------------------------------------------
        // Assert – the exclusive bounds themselves are rejected
        // -----------------------------------------------------------------
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert("10"));
        assertThrows(IllegalArgumentException.class, () -> exclusive.convert("20"));

        // -----------------------------------------------------------------
        // Assert – a value strictly inside the exclusive range is accepted
        // -----------------------------------------------------------------
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));
    }
}
