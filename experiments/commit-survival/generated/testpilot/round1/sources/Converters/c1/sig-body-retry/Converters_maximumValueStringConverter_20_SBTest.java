package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#maximumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_maximumValueStringConverter_20_SBTest {

    @Test
    public void testMaximumValueStringConverter() {
        // ----- delegate that converts a String to Integer -----
        Converter<Integer> delegate = Integer::valueOf;

        // ----- inclusive = true, maximum = 10 -----
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(delegate, "10", true);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // the maximum itself is accepted when inclusive
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // values above the maximum must cause an exception
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value and indicate inclusivity
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("10"),
                            Matchers.containsString("inclusive")
                    ));
        }

        // ----- inclusive = false, maximum = 20 -----
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(delegate, "20", false);

        // values below the maximum are accepted
        assertEquals(Integer.valueOf(19), exclusiveConverter.convert("19"));
        // the maximum itself is NOT accepted when exclusive
        try {
            exclusiveConverter.convert("20");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should contain the configured maximum value and indicate exclusivity
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("20"),
                            Matchers.not(Matchers.containsString("inclusive"))
                    ));
        }

        // values above the maximum must also cause an exception
        try {
            exclusiveConverter.convert("21");
            fail("Expected IllegalArgumentException for value above exclusive maximum");
        } catch (IllegalArgumentException e) {
            // same message checks as above
            assertThat(e.getMessage(),
                    Matchers.allOf(
                            Matchers.containsString("20"),
                            Matchers.not(Matchers.containsString("inclusive"))
                    ));
        }
    }
}
