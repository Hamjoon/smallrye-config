package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_21_SBDTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- happy path – inclusive -------------------------------------------------
        Comparator<Integer> intComparator = Integer::compareTo;
        Converter<Integer> intDelegate = Integer::valueOf; // parses a string to Integer

        // maximum = 10, inclusive = true
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                intComparator, intDelegate, "10", true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value equal to the maximum is accepted because inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted because it is implementation‑specific
        }

        // ----- exclusive path ---------------------------------------------------------
        // maximum = 10, inclusive = false
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                intComparator, intDelegate, "10", false);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // value equal to the maximum must be rejected because inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- delegate conversion failure --------------------------------------------
        // Mock a delegate that throws when converting the supplied maximum string
        @SuppressWarnings("unchecked")
        Converter<Integer> failingDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(failingDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot parse"));

        try {
            Converters.maximumValueStringConverter(intComparator, failingDelegate, "bad", true);
            fail("Expected IllegalArgumentException when delegate fails to convert the maximum value");
        } catch (IllegalArgumentException expected) {
            // expected – the method should propagate the delegate's exception
        }
    }
}
