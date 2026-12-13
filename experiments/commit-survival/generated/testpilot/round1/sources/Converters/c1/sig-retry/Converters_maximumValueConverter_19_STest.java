package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Comparator;

public class Converters_maximumValueConverter_19_STest {

    @Test
    public void testMaximumValueConverter() {
        // Arrange – a simple integer delegate converter and natural order comparator
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };
        Comparator<Integer> comparator = Integer::compareTo;

        // Inclusive mode – value equal to the maximum is accepted
        Converter<Integer> inclusive = Converters.maximumValueConverter(comparator, delegate, 10, true);
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));

        // Exclusive mode – value equal to the maximum must be rejected
        Converter<Integer> exclusive = Converters.maximumValueConverter(comparator, delegate, 10, false);
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException because the value equals the exclusive maximum");
        } catch (IllegalArgumentException expected) {
            // expected exception – message is not asserted to keep the test robust against localisation
        }
    }
}
