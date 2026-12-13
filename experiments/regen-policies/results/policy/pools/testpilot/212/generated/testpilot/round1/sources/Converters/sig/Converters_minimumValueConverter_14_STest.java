package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_minimumValueConverter_14_STest {

    @Test
    public void testMinimumValueConverter() {
        // A simple delegate converter that parses an Integer from a String
        Converter<Integer> delegate = new Converter<Integer>() {
            @Override
            public Integer convert(String value) {
                return Integer.valueOf(value);
            }
        };

        // ---------- inclusive = true ----------
        // Minimum value is 10, inclusive => 10 is allowed
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 10, true);

        // value equal to the minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(15), inclusiveConverter.convert("15"));

        // value lower than the minimum should cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.minimumValueNotMet(10, true);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // ---------- inclusive = false ----------
        // Minimum value is 10, exclusive => 10 is NOT allowed
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 10, false);

        // value greater than the minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // value equal to the minimum should cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.minimumValueNotMet(10, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // value lower than the minimum should also cause an IllegalArgumentException
        try {
            exclusiveConverter.convert("5");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.minimumValueNotMet(10, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }
    }
}
