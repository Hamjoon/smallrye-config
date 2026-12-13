package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_rangeValueStringConverter_25_SBTest {

    @Test
    public void testRangeValueStringConverter() {
        // ----- setup common objects -----
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf; // simple delegate that parses an Integer

        // ----- inclusive range [10,20] -----
        Converter<Integer> inclusive = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value as String
                true,   // lower bound inclusive
                "20",   // maximum value as String
                true    // upper bound inclusive
        );

        // values inside the range should be converted correctly
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(20), inclusive.convert("20"));

        // values outside the range must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below the inclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            inclusive.convert("21");
            fail("Expected IllegalArgumentException for value above the inclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // ----- exclusive range (10,20) -----
        Converter<Integer> exclusive = Converters.rangeValueStringConverter(
                comparator,
                delegate,
                "10",   // minimum value as String
                false, // lower bound exclusive
                "20",   // maximum value as String
                false  // upper bound exclusive
        );

        // value strictly inside the range should be accepted
        assertEquals(Integer.valueOf(15), exclusive.convert("15"));

        // boundary values must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            exclusive.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // values clearly outside the range must also be rejected
        try {
            exclusive.convert("9");
            fail("Expected IllegalArgumentException for value below the exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        try {
            exclusive.convert("21");
            fail("Expected IllegalArgumentException for value above the exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
