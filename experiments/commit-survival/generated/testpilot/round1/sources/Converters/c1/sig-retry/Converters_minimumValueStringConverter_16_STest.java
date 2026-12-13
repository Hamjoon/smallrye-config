package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#minimumValueStringConverter(Converter, String, boolean)}.
 */
public class Converters_minimumValueStringConverter_16_STest {

    @Test
    public void testMinimumValueStringConverter() {
        // Simple delegate that converts a String to Integer
        Converter<Integer> delegate = Integer::valueOf;

        // ---------- inclusive = true ----------
        Converter<Integer> inclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", true);

        // value equal to the minimum is accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // value lower than the minimum must cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the inclusive minimum");
        } catch (IllegalArgumentException e) {
            // The actual message uses the error code SRCFG00006, so we assert on that.
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00006"));
        }

        // ---------- inclusive = false ----------
        Converter<Integer> exclusiveConverter = Converters.minimumValueStringConverter(delegate, "10", false);

        // value greater than the minimum is accepted
        assertEquals(Integer.valueOf(15), exclusiveConverter.convert("15"));
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // value equal to the minimum must cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to the exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00006"));
        }

        // value lower than the minimum must also cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below the exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("SRCFG00006"));
        }
    }
}
