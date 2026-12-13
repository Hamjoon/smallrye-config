package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;

public class Converters_maximumValueConverter_19_STest {

    @Test
    public void testMaximumValueConverter() {
        // Inclusive case: values up to and including the maximum are accepted
        Comparator<Integer> intComparator = Comparator.naturalOrder();
        Converter<Integer> intDelegate = Integer::valueOf;
        int maxInclusive = 10;
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                intComparator, intDelegate, maxInclusive, true);

        // value below maximum
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value exactly at maximum (inclusive)
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value above maximum should cause IllegalArgumentException
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // Exclusive case: values must be strictly less than the maximum
        int maxExclusive = 10;
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                intComparator, intDelegate, maxExclusive, false);

        // value below maximum
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        // value exactly at maximum (exclusive) should fail
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }

        // value above maximum should also fail
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception
        }
    }
}
