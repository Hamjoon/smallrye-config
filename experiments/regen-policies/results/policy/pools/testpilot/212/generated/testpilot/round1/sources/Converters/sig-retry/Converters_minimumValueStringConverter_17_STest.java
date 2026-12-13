package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter; // corrected import
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple Integer converter and natural order comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = s -> Integer.valueOf(s);

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                true);

        // Values equal to or greater than the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        assertEquals(Integer.valueOf(20), inclusiveConverter.convert("20"));

        // Values below the minimum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // ---------- inclusive = false (exclusive) ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(
                comparator,
                delegate,
                "10",
                false);

        // Values strictly greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));
        assertEquals(Integer.valueOf(30), exclusiveConverter.convert("30"));

        // Values equal to or below the minimum must cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
