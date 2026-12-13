package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Arrange ------------------------------------------------------------
        Comparator<Integer> comparator = Integer::compareTo;

        // a mock delegate that simply returns the integer represented by the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("2")).thenReturn(2);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // min = 3 (inclusive), max = 10 (exclusive)
        Converter<Integer> rangeConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                3,               // minimumValue
                true,            // minInclusive
                10,              // maximumValue
                false            // maxInclusive
        );

        // Act & Assert --------------------------------------------------------
        // value inside the range
        assertEquals(Integer.valueOf(5), rangeConverter.convert("5"));

        // value equal to the inclusive lower bound
        assertEquals(Integer.valueOf(3), rangeConverter.convert("3"));

        // value equal to the exclusive upper bound must fail
        try {
            rangeConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException e) {
            String expected = ConfigMessages.msgRangeValueOutOfBounds(
                    Integer.valueOf(3), true,
                    Integer.valueOf(10), false);
            assertThat(e.getMessage(), containsString(expected));
        }

        // value below the lower bound must fail
        try {
            rangeConverter.convert("2");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException e) {
            String expected = ConfigMessages.msgRangeValueOutOfBounds(
                    Integer.valueOf(3), true,
                    Integer.valueOf(10), false);
            assertThat(e.getMessage(), containsString(expected));
        }

        // value above the upper bound must fail
        try {
            rangeConverter.convert("11");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException e) {
            String expected = ConfigMessages.msgRangeValueOutOfBounds(
                    Integer.valueOf(3), true,
                    Integer.valueOf(10), false);
            assertThat(e.getMessage(), containsString(expected));
        }

        // Verify that the delegate was called exactly once for each distinct input
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("3");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("2");
        Mockito.verify(delegate).convert("11");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
