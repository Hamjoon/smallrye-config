package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;
import java.util.Comparator;

public class Converters_maximumValueStringConverter_21_STest {

    @Test
    public void testMaximumValueStringConverter() {
        // Arrange – a simple Integer converter and a natural order comparator
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Comparator<Integer> natural = Integer::compareTo;

        // Stub the delegate for all values we will use in the test
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("5")).thenReturn(5);
        Mockito.when(delegate.convert("11")).thenReturn(11);
        Mockito.when(delegate.convert("9")).thenReturn(9);

        // ---- Inclusive mode (value <= maximum is allowed) -----------------
        Converter<Integer> inclusiveConverter = Converters.maximumValueStringConverter(
                natural, delegate, "10", true);

        // value below maximum – should succeed
        Integer resultBelow = inclusiveConverter.convert("5");
        assertEquals(Integer.valueOf(5), resultBelow);
        Mockito.verify(delegate).convert("5");

        // value equal to maximum – should succeed because inclusive = true
        Integer resultEqual = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), resultEqual);
        // at this point the delegate should have been called twice for "10"
        // (once during construction, once for the conversion above)
        Mockito.verify(delegate, Mockito.times(2)).convert("10");

        // value above maximum – should fail
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value above inclusive maximum");
        } catch (IllegalArgumentException e) {
            // The message should contain the configured maximum value
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
        // conversion of "11" must have been attempted
        Mockito.verify(delegate).convert("11");

        // ---- Exclusive mode (value < maximum is allowed) -----------------
        Converter<Integer> exclusiveConverter = Converters.maximumValueStringConverter(
                natural, delegate, "10", false);

        // value below maximum – should succeed
        Integer resultBelowEx = exclusiveConverter.convert("9");
        assertEquals(Integer.valueOf(9), resultBelowEx);
        Mockito.verify(delegate).convert("9");

        // value equal to maximum – should fail because inclusive = false
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(), Matchers.containsString("10"));
        }
        // conversion of "10" for the exclusive check adds a third invocation
        Mockito.verify(delegate, Mockito.times(3)).convert("10");

        // Verify that no other interactions have occurred
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
