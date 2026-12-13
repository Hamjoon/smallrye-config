package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.ConfigException;
import io.smallrye.config.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.containsString;
import org.mockito.Mockito;
import java.util.Comparator;

/**
 * Tests for {@link Converters#minimumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_SBDTest {

    @Test
    public void testMinimumValueConverter() {
        // Comparator for Integer values
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock delegate converter that simply returns the Integer parsed from the String
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // --------------------------------------------------------------------
        // Inclusive minimum (value >= 10 is allowed)
        // --------------------------------------------------------------------
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,
                true);

        // Value equal to the minimum should succeed
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));

        // Value greater than the minimum should also succeed
        assertEquals(Integer.valueOf(11), inclusiveConverter.convert("11"));

        // Value below the minimum must raise a ConfigException
        try {
            inclusiveConverter.convert("9");
            fail("Expected ConfigException for value below inclusive minimum");
        } catch (ConfigException e) {
            // Verify that the message contains the expected hint (optional)
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // --------------------------------------------------------------------
        // Exclusive minimum (value > 10 is required)
        // --------------------------------------------------------------------
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                comparator,
                delegate,
                10,
                false);

        // Value equal to the minimum must fail
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value equal to exclusive minimum");
        } catch (ConfigException e) {
            // Expected path
        }

        // Value greater than the minimum should succeed
        assertEquals(Integer.valueOf(11), exclusiveConverter.convert("11"));

        // Value below the minimum must also fail
        try {
            exclusiveConverter.convert("9");
            fail("Expected ConfigException for value below exclusive minimum");
        } catch (ConfigException e) {
            // Expected path
        }
    }
}
