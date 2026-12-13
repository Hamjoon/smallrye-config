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
        // ---------- shared test data ----------
        Comparator<Integer> naturalOrder = Integer::compareTo;
        Integer minimum = 10;

        // ---------- inclusive case ----------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegateInc = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegateInc.convert("15")).thenReturn(15);
        Mockito.when(delegateInc.convert("10")).thenReturn(10);

        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(
                naturalOrder,
                delegateInc,
                minimum,
                true);

        // value greater than minimum – should succeed
        Integer resultGreater = inclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), resultGreater);
        Mockito.verify(delegateInc).convert("15");

        // value equal to minimum – inclusive, should also succeed
        Integer resultEqual = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), resultEqual);
        Mockito.verify(delegateInc).convert("10");

        // ---------- exclusive case ----------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegateExc = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegateExc.convert("15")).thenReturn(15);
        // note: we do NOT stub "10" because it must never be called

        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(
                naturalOrder,
                delegateExc,
                minimum,
                false);

        // value greater than minimum – should succeed
        Integer resultExcGreater = exclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), resultExcGreater);
        Mockito.verify(delegateExc).convert("15");

        // value equal to minimum – exclusive, should fail with the expected message
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            String expectedMessage = ConfigMessages.MESSAGES.invalidMinimumValue(minimum);
            assertThat(e.getMessage(), Matchers.containsString(expectedMessage));
        }
        // delegate must not have been invoked for the failing value
        Mockito.verify(delegateExc, Mockito.never()).convert("10");
    }
}
