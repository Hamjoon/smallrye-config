package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_21_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- setup ---------------------------------------------------------
        Comparator<Integer> naturalOrder = Comparator.naturalOrder();
        Converter<Integer> intConverter = Integer::valueOf; // simple delegate

        // ----- inclusive = true ---------------------------------------------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder,
                intConverter,
                "10",          // maximum value as a string
                true);         // inclusive

        // values below the maximum must be accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself must be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // a value greater than the maximum must cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected an IllegalArgumentException for value exceeding the inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted because it is implementation‑specific
        }

        // ----- inclusive = false --------------------------------------------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                naturalOrder,
                intConverter,
                "10",          // same maximum value
                false);        // exclusive

        // values below the maximum must be accepted
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // the maximum itself must be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected an IllegalArgumentException for value equal to the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // a value greater than the maximum must also be rejected
        try {
            exclusiveConverter.convert("11");
            fail("Expected an IllegalArgumentException for value exceeding the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
