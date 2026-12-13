package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_rangeValueConverter_22_SBTest {

    @Test
    public void testRangeValueConverter() {
        // Simple delegate that parses an integer from a string
        Converter<Integer> delegate = Integer::valueOf;

        // Inclusive range [5,10]
        Converter<Integer> inclusive = Converters.rangeValueConverter(delegate, 5, true, 10, true);
        // values on the boundaries must be accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // a value inside the range must be accepted
        assertEquals(Integer.valueOf(7), inclusive.convert("7"));

        // values outside the inclusive range must cause an IllegalArgumentException
        try {
            inclusive.convert("4");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // Exclusive range (5,10)
        Converter<Integer> exclusive = Converters.rangeValueConverter(delegate, 5, false, 10, false);
        // values strictly inside the range must be accepted
        assertEquals(Integer.valueOf(6), exclusive.convert("6"));
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // values on the boundaries must be rejected
        try {
            exclusive.convert("5");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        // values outside the exclusive range must also be rejected
        try {
            exclusive.convert("4");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
        try {
            exclusive.convert("11");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
