package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config._private.ConfigMessages.ConfigException;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Comparator;

import static org.junit.Assert.*;
import static org.hamcrest.Matchers.*;
import static org.hamcrest.MatcherAssert.assertThat;

/**
 * Tests for {@link Converters#minimumValueConverter(Comparator, Converter, Object, boolean)}.
 */
public class Converters_minimumValueConverter_15_STest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Arrange -------------------------------------------------------
        Comparator<Integer> comparator = Integer::compareTo;

        // Mock a delegate converter that simply parses the supplied string.
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("4")).thenReturn(4);
        Mockito.when(delegate.convert("3")).thenReturn(3);

        // Inclusive version – value must be >= 4
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                comparator, delegate, 4, true);

        // Exclusive version – value must be > 4
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                comparator, delegate, 4, false);

        // ----- Act & Assert --------------------------------------------------

        // 1. Value greater than the minimum passes (inclusive)
        Integer result = inclusiveConverter.convert("5");
        assertEquals(Integer.valueOf(5), result);

        // 2. Value equal to the minimum passes when inclusive = true
        result = inclusiveConverter.convert("4");
        assertEquals(Integer.valueOf(4), result);

        // 3. Value equal to the minimum fails when inclusive = false
        try {
            exclusiveConverter.convert("4");
            fail("Expected ConfigException because value equals the exclusive minimum");
        } catch (ConfigException e) {
            // Verify that the exception message mentions the minimum value
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // 4. Value lower than the minimum fails for both inclusive and exclusive
        try {
            inclusiveConverter.convert("3");
            fail("Expected ConfigException because value is below the inclusive minimum");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), containsString("minimum"));
        }

        try {
            exclusiveConverter.convert("3");
            fail("Expected ConfigException because value is below the exclusive minimum");
        } catch (ConfigException e) {
            assertThat(e.getMessage(), containsString("minimum"));
        }

        // Verify that the delegate was called the expected number of times
        Mockito.verify(delegate, Mockito.times(5)).convert(Mockito.anyString());
    }
}
