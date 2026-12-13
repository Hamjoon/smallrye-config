package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;
import java.util.Comparator;

public class Converters_maximumValueConverter_19_SBTest {

    @Test
    public void testMaximumValueConverter() {
        // ----- arrange -------------------------------------------------------
        // a comparator that delegates to Integer.compare but is also a Mockito mock
        @SuppressWarnings("unchecked")
        Comparator<Integer> comparator = (Comparator<Integer>) Mockito.mock(Comparator.class);
        Mockito.when(comparator.compare(Mockito.anyInt(), Mockito.anyInt()))
               .thenAnswer(invocation -> Integer.compare(
                       invocation.getArgument(0, Integer.class),
                       invocation.getArgument(1, Integer.class)));

        // a simple delegate converter that parses an Integer from a String
        Converter<Integer> delegate = s -> Integer.valueOf(s);

        Integer maxValue = 10;

        // ----- act & assert (exclusive maximum) -------------------------------
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, maxValue, false);

        // value below the maximum should be accepted
        Integer below = exclusiveConverter.convert("5");
        assertEquals(Integer.valueOf(5), below);
        // the comparator must have been used to compare 5 with the maximum (10)
        Mockito.verify(comparator).compare(5, maxValue);

        // value equal to the maximum must be rejected when exclusive
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            // the message should come from ConfigMessages
            String expectedMsg = ConfigMessages.msgMaximumValueExceeded(maxValue, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // value above the maximum must be rejected
        try {
            exclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above maximum");
        } catch (IllegalArgumentException e) {
            String expectedMsg = ConfigMessages.msgMaximumValueExceeded(maxValue, false);
            assertThat(e.getMessage(), containsString(expectedMsg));
        }

        // ----- act & assert (inclusive maximum) --------------------------------
        // reset mock interactions for a clean verification
        Mockito.reset(comparator);
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(
                comparator, delegate, maxValue, true);

        // value equal to the maximum is now accepted
        Integer equal = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), equal);
        // comparator must have been called for the equality check
        Mockito.verify(comparator).compare(10, maxValue);
    }
}
