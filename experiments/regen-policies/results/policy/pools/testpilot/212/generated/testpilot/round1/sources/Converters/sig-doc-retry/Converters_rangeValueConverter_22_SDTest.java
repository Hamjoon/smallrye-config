package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#rangeValueConverter(Converter, Comparable, boolean, Comparable, boolean)}.
 */
public class Converters_rangeValueConverter_22_SDTest {

    @Test
    public void testRangeValueConverter() {
        // --------------------------------------------------------------------
        // Prepare a mock delegate converter that simply returns the Integer value
        // represented by the supplied String.
        // --------------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("1")).thenReturn(1);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);

        // --------------------------------------------------------------------
        // 1) Inclusive range [1,10] – all three values must be accepted.
        // --------------------------------------------------------------------
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 1, true, 10, true);
        assertEquals(Integer.valueOf(1), inclusive.convert("1"));
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // Verify that the delegate was actually invoked for each conversion.
        Mockito.verify(delegate).convert("1");
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("10");

        // --------------------------------------------------------------------
        // 2) Exclusive range (1,10) – the interior value is accepted,
        //    the boundaries must cause a failure.
        // --------------------------------------------------------------------
        // Reset interactions so we can verify calls for the exclusive case.
        Mockito.reset(delegate);
        Mockito.when(delegate.convert("1")).thenReturn(1);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("10")).thenReturn(10);

        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate, 1, false, 10, false);

        // Value inside the range should succeed.
        assertEquals(Integer.valueOf(5), exclusive.convert("5"));
        Mockito.verify(delegate).convert("5");

        // Lower bound (exclusive) – should throw an exception.
        try {
            exclusive.convert("1");
            fail("Expected an exception for value equal to the exclusive lower bound");
        } catch (Exception e) {
            // Expected – the exact exception type is implementation‑specific,
            // but it must be a RuntimeException (ConfigException extends RuntimeException).
            assertTrue(e instanceof RuntimeException);
        }

        // Upper bound (exclusive) – should also throw an exception.
        try {
            exclusive.convert("10");
            fail("Expected an exception for value equal to the exclusive upper bound");
        } catch (Exception e) {
            assertTrue(e instanceof RuntimeException);
        }
    }
}
