package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import java.util.Comparator;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ---------- Inclusive minimum ----------
        Comparator<Integer> intComparator = Integer::compareTo;
        Converter<Integer> intDelegate = Integer::valueOf; // normal delegate that parses ints

        // minimum = 5, inclusive = true
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                intComparator, intDelegate, "5", true);

        // value greater than minimum should succeed
        assertEquals(Integer.valueOf(6), inclusiveConverter.convert("6"));
        // value equal to minimum should succeed because inclusive = true
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value lower than minimum should fail
        try {
            inclusiveConverter.convert("4");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Exclusive minimum ----------
        // minimum = 5, inclusive = false
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                intComparator, intDelegate, "5", false);

        // value greater than minimum should succeed
        assertEquals(Integer.valueOf(6), exclusiveConverter.convert("6"));
        // value equal to minimum should fail because inclusive = false
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Failure converting the supplied minimum value ----------
        @SuppressWarnings("unchecked")
        Converter<Integer> failingDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(failingDelegate.convert("bad")).thenThrow(new NumberFormatException("bad number"));

        try {
            Converters.minimumValueStringConverter(intComparator, failingDelegate, "bad", true);
            fail("Expected IllegalArgumentException when the minimum value cannot be converted");
        } catch (IllegalArgumentException e) {
            // The cause should be the original conversion exception
            assertTrue(e.getCause() instanceof NumberFormatException);
        }
    }
}
