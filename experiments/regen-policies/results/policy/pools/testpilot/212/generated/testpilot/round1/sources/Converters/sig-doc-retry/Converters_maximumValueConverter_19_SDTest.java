package io.smallrye.config;

import io.smallrye.config.Converter; // corrected import
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // Simple natural order comparator for Integer
        Comparator<Integer> comparator = Integer::compareTo;

        // Delegate converter that parses a String into an Integer
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        int max = 10;

        // ---------- Inclusive maximum ----------
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(comparator, delegate, max, true);

        // Values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // Value equal to the maximum is accepted when inclusive = true
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value above the maximum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Exclusive maximum ----------
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(comparator, delegate, max, false);

        // Values below the maximum are still accepted
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));

        // Value equal to the maximum must now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ---------- Null argument checks ----------
        // Null comparator
        try {
            Converters.maximumValueConverter(null, delegate, max, true);
            fail("Expected NullPointerException for null comparator");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null delegate
        try {
            Converters.maximumValueConverter(comparator, null, max, true);
            fail("Expected NullPointerException for null delegate");
        } catch (NullPointerException expected) {
            // expected
        }

        // Null maximum value
        try {
            Converters.maximumValueConverter(comparator, delegate, null, true);
            fail("Expected NullPointerException for null maximum value");
        } catch (NullPointerException expected) {
            // expected
        }
    }
}
