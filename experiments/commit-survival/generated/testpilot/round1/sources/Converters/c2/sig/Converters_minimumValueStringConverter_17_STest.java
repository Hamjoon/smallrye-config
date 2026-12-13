package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import java.util.Comparator;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.is;

public class Converters_minimumValueStringConverter_17_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Arrange – a simple Integer converter and natural ordering comparator
        Comparator<Integer> comparator = Integer::compareTo;
        Converter<Integer> delegate = s -> Integer.valueOf(s);

        // Inclusive minimum = 10
        Converter<Integer> inclusive = Converters.minimumValueStringConverter(comparator, delegate, "10", true);
        // Values equal to or greater than the minimum should be accepted
        assertThat(inclusive.convert("10"), is(10));
        assertThat(inclusive.convert("25"), is(25));

        // Exclusive minimum = 10
        Converter<Integer> exclusive = Converters.minimumValueStringConverter(comparator, delegate, "10", false);
        // Values strictly greater than the minimum should be accepted
        assertThat(exclusive.convert("11"), is(11));
        assertThat(exclusive.convert("100"), is(100));

        // Verify that values below the inclusive minimum cause an exception with the correct message
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            assertEquals(ConfigMessages.msgMinimumValueNotMet("9", "10", true), e.getMessage());
        }

        // Verify that the exact minimum value is rejected when the bound is exclusive
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertEquals(ConfigMessages.msgMinimumValueNotMet("10", "10", false), e.getMessage());
        }
    }
}
