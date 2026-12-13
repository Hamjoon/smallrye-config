package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Setup -----
        // Comparator for Integer (natural order)
        Comparator<Integer> comparator = Integer::compareTo;

        // Delegate converter that simply parses the string to Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // ----- Inclusive = true -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                true);            // inclusive

        // Value equal to minimum should be accepted
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value greater than minimum should be accepted
        assertEquals(Integer.valueOf(11), inclusiveConverter.convert("11"));

        // Value less than minimum should cause an IllegalArgumentException
        try {
            inclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below inclusive minimum");
        } catch (IllegalArgumentException e) {
            // Verify that the message contains the expected hint about the minimum value
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.minimumValue("9", 10, true)));
        }

        // ----- Inclusive = false -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,               // minimum value
                false);           // exclusive

        // Value equal to minimum should now be rejected
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.minimumValue("10", 10, false)));
        }

        // Value greater than minimum should be accepted
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // Value less than minimum should still be rejected
        try {
            exclusiveConverter.convert("9");
            fail("Expected IllegalArgumentException for value below exclusive minimum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.minimumValue("9", 10, false)));
        }

        // Verify that the delegate was called the expected number of times
        Mockito.verify(delegate, Mockito.times(5)).convert(Mockito.anyString());
    }
}
