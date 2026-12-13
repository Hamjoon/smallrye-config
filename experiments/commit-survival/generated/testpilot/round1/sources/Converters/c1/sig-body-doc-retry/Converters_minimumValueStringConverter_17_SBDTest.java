package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import java.util.Comparator;

import static org.junit.Assert.*;

public class Converters_minimumValueStringConverter_17_SBDTest {

    @Test
    public void testMinimumValueStringConverter() {
        // ----- Normal operation, inclusive minimum -----
        Converter<Integer> intDelegate = Integer::valueOf;
        Comparator<Integer> intComparator = Integer::compareTo;

        Converter<Integer> inclusive = Converters.minimumValueStringConverter(
                intComparator, intDelegate, "10", true);

        // value equal to the minimum is accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), inclusive.convert("11"));
        // value lower than the minimum must be rejected
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }

        // ----- Normal operation, exclusive minimum -----
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(
                intComparator, intDelegate, "10", false);

        // value equal to the minimum is rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        // value lower than the minimum is rejected
        try {
            exclusive.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (Exception e) {
            assertTrue(e instanceof IllegalArgumentException);
        }

        // ----- Failure when the delegate cannot convert the supplied minimum string -----
        Converter<Integer> badDelegate = s -> {
            throw new NumberFormatException("cannot parse");
        };
        try {
            Converters.minimumValueStringConverter(intComparator, badDelegate, "notANumber", true);
            fail("Expected IllegalArgumentException because the delegate failed to convert the minimum value");
        } catch (IllegalArgumentException expected) {
            // expected path
        }
    }
}
