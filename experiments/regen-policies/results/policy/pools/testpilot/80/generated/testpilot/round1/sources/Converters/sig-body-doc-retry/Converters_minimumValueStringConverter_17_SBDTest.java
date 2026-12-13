package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ------------------------------------------------------------
        // 1. Normal delegate (String -> Integer) – inclusive = true
        // ------------------------------------------------------------
        Comparator<Integer> intComparator = Integer::compareTo;
        Converter<Integer> intDelegate = Integer::valueOf;

        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                intComparator,
                intDelegate,
                "10",
                true);

        // value equal to the minimum is accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), inclusiveConverter.convert("11"));
        // value lower than the minimum must be rejected
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ------------------------------------------------------------
        // 2. Normal delegate – inclusive = false
        // ------------------------------------------------------------
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                intComparator,
                intDelegate,
                "10",
                false);

        // value equal to the minimum is rejected when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
        // value lower than the minimum is rejected
        try {
            exclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ------------------------------------------------------------
        // 3. Delegate conversion failure for the supplied minimum value
        // ------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> failingDelegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(failingDelegate.convert("bad")).thenThrow(new IllegalArgumentException("cannot convert"));

        try {
            Converters.minimumValueStringConverter(intComparator, failingDelegate, "bad", true);
            fail("Expected IllegalArgumentException because the minimum value cannot be converted");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
