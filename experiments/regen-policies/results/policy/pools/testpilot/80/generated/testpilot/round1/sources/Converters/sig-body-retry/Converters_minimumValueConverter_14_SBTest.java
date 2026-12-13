package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;               // <-- added import
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_14_SBTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- a simple delegate that converts a String to Integer -----
        Converter<Integer> delegate = Integer::valueOf;

        // ----- inclusive minimum (value >= 10 is accepted) -----
        Converter<Integer> inclusive = Converters.minimumValueConverter(delegate, 10, true);

        // values equal to the minimum are accepted
        assertEquals(Integer.valueOf(10), inclusive.convert("10"));
        // values greater than the minimum are accepted
        assertEquals(Integer.valueOf(25), inclusive.convert("25"));

        // values lower than the minimum must cause an IllegalArgumentException
        try {
            inclusive.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured minimum value and indicate inclusivity
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("minimum"),
                            Matchers.containsString("10"),
                            Matchers.containsString("inclusive")));
        }

        // ----- exclusive minimum (value > 10 is accepted) -----
        Converter<Integer> exclusive = Converters.minimumValueConverter(delegate, 10, false);

        // value equal to the minimum must be rejected
        try {
            exclusive.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured minimum value and indicate exclusivity
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("minimum"),
                            Matchers.containsString("10"),
                            Matchers.containsString("exclusive")));
        }

        // values greater than the minimum are accepted
        assertEquals(Integer.valueOf(11), exclusive.convert("11"));
        assertEquals(Integer.valueOf(100), exclusive.convert("100"));
    }
}
