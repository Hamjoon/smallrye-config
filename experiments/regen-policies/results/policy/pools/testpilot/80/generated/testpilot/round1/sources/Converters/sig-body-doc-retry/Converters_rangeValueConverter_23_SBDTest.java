package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;

import java.util.Comparator;

/**
 * Tests for {@link Converters#rangeValueConverter(Comparator, Converter, Object, boolean, Object, boolean)}.
 */
public class Converters_rangeValueConverter_23_SBDTest {

    @Test
    public void testRangeValueConverter() {
        // ----- Setup a simple Integer delegate converter -----
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> comparator = Comparator.naturalOrder();

        // ----- Inclusive range: [10, 20] -----
        Converter<Integer> inclusiveConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimumValue
                true,             // minInclusive
                20,               // maximumValue
                true              // maxInclusive
        );

        // value inside the range should be returned unchanged
        Integer inside = inclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), inside);

        // value equal to the lower bound should be accepted
        Integer lowerBound = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), lowerBound);

        // value equal to the upper bound should be accepted
        Integer upperBound = inclusiveConverter.convert("20");
        assertEquals(Integer.valueOf(20), upperBound);

        // ----- Exclusive range: (10, 20) -----
        Converter<Integer> exclusiveConverter = Converters.rangeValueConverter(
                comparator,
                delegate,
                10,               // minimumValue
                false,            // minInclusive
                20,               // maximumValue
                false             // maxInclusive
        );

        // value strictly inside the range should succeed
        Integer insideExclusive = exclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), insideExclusive);

        // value equal to the lower bound must fail
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive lower bound");
        } catch (IllegalArgumentException expected) {
            // expected – message is not asserted, only the exception type
        }

        // value equal to the upper bound must fail
        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value below the lower bound must fail
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below lower bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }

        // value above the upper bound must fail
        try {
            exclusiveConverter.convert("25");
            fail("Expected IllegalArgumentException for value above upper bound");
        } catch (IllegalArgumentException expected) {
            // expected
        }
    }
}
