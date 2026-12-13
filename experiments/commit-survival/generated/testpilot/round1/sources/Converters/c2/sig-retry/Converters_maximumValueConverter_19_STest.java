package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import java.util.Comparator;

/**
 * Tests for {@link Converters#maximumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_maximumValueConverter_19_STest {

    @Test
    public void testMaximumValueConverter() {
        // Arrange – a simple Integer converter with natural ordering
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = Integer::valueOf;
        Integer maximum = 10;

        // ---- Inclusive mode (value == maximum is allowed) ----
        Converter<Integer> inclusive = Converters.maximumValueConverter(comparator, delegate, maximum, true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusive.convert("5"));
        // the maximum itself is accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));

        // a value greater than the maximum must cause an exception
        try {
            inclusive.convert("11");
            fail("Expected IllegalArgumentException for value exceeding the inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }

        // ---- Exclusive mode (value == maximum is NOT allowed) ----
        Converter<Integer> exclusive = Converters.maximumValueConverter(comparator, delegate, maximum, false);

        // values strictly below the maximum are accepted
        assertEquals(Integer.valueOf(9), exclusive.convert("9"));

        // the maximum itself must now be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
    }
}
