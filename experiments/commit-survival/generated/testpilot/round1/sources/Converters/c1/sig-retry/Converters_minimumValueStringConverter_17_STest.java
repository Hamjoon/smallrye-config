package io.smallrye.config;

import io.smallrye.config.Converter; // Fixed import: the Converter interface is in io.smallrye.config
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Comparator, Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_17_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Arrange – a simple Integer converter and natural order comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = s -> Integer.valueOf(s);
        String minimum = "10";

        // Act – inclusive minimum (value >= 10 is allowed)
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(comparator, delegate, minimum, true);

        // Assert – values at, above and below the minimum
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        assertEquals(Integer.valueOf(15), inclusive.convert("15"));
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // the message should mention the configured minimum value
            assertThat(e.getMessage(), Matchers.containsString(minimum));
        }

        // Act – exclusive minimum (value > 10 is allowed)
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(comparator, delegate, minimum, false);

        // Assert – value equal to the minimum must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString(minimum));
        }
        // Value strictly greater than the minimum is accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
    }
}
