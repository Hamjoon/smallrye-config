package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#minimumValueConverter(Converter, Comparable, boolean)}.
 */
public class Converters_minimumValueConverter_14_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Setup a mock delegate that simply parses an Integer from a String -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("3")).thenReturn(3);
        Mockito.when(delegate.convert("2")).thenReturn(2);

        // ----- Inclusive minimum (minimum = 3, inclusive = true) -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, 3, true);

        // value greater than minimum
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        // value equal to minimum
        assertEquals(Integer.valueOf(3), inclusiveConverter.convert("3"));
        // verify delegate was used for both conversions
        Mockito.verify(delegate).convert("5");
        Mockito.verify(delegate).convert("3");

        // ----- Exclusive minimum (minimum = 3, inclusive = false) -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, 3, false);

        // value greater than minimum should succeed
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));
        Mockito.verify(delegate).convert("5");

        // value equal to minimum should fail
        try {
            exclusiveConverter.convert("3");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages
            String expectedMsg = ConfigMessages.msg.minimumValue(3, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // value lower than minimum should also fail
        try {
            exclusiveConverter.convert("2");
            fail("Expected IllegalArgumentException for value below minimum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msg.minimumValue(3, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // Verify delegate was called for the failing conversions as well
        Mockito.verify(delegate).convert("3");
        Mockito.verify(delegate).convert("2");
    }
}
