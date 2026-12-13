package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueConverter_23_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // ----- Setup ---------------------------------------------------------
        // Natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter that simply returns the Integer parsed from the string
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("0")).thenReturn(0);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);
        Mockito.when(delegate.convert("-1")).thenReturn(-1);
        Mockito.when(delegate.convert("1")).thenReturn(1);
        Mockito.when(delegate.convert("9")).thenReturn(9);

        // ----- Test inclusive range (1 .. 10) --------------------------------
        Converter<Integer> inclusiveRange = Converters.rangeValueConverter(
                comparator,
                delegate,
                1,               // minimumValue
                true,            // minInclusive
                10,              // maximumValue
                true);           // maxInclusive

        // value inside the range
        assertEquals(Integer.valueOf(5), inclusiveRange.convert("5"));

        // value equal to lower bound (inclusive)
        assertEquals(Integer.valueOf(1), inclusiveRange.convert("1"));

        // value equal to upper bound (inclusive)
        assertEquals(Integer.valueOf(10), inclusiveRange.convert("10"));

        // value below lower bound -> should throw IllegalArgumentException
        try {
            inclusiveRange.convert("0");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            // Verify that the message comes from ConfigMessages (best‑effort check)
            assertTrue(e.getMessage().contains("range"));
        }

        // value above upper bound -> should throw IllegalArgumentException
        try {
            inclusiveRange.convert("11");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("range"));
        }

        // ----- Test exclusive range (1 .. 10, exclusive) --------------------
        Converter<Integer> exclusiveRange = Converters.rangeValueConverter(
                comparator,
                delegate,
                1,               // minimumValue
                false,           // minInclusive
                10,              // maximumValue
                false);          // maxInclusive

        // value strictly inside the range
        assertEquals(Integer.valueOf(5), exclusiveRange.convert("5"));
        assertEquals(Integer.valueOf(9), exclusiveRange.convert("9"));

        // value equal to lower bound (exclusive) -> should fail
        try {
            exclusiveRange.convert("1");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("range"));
        }

        // value equal to upper bound (exclusive) -> should fail
        try {
            exclusiveRange.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("range"));
        }

        // value below lower bound -> should fail
        try {
            exclusiveRange.convert("-1");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("range"));
        }

        // value above upper bound -> should fail
        try {
            exclusiveRange.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertTrue(e.getMessage().contains("range"));
        }

        // Verify that delegate.convert was called for each input we exercised
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("0");
        Mockito.verify(delegate).convert("10");
        Mockito.verify(delegate).convert("11");
        Mockito.verify(delegate).convert("-1");
        Mockito.verify(delegate).convert("1");
        Mockito.verify(delegate).convert("9");
    }
}
