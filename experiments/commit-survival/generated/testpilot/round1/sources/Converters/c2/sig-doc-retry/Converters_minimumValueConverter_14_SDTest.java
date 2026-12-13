package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_minimumValueConverter_14_SDTest {

    @Test
    public void testMinimumValueConverter() {
        // ----- Setup -----
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Integer minimum = 10;

        // Mock behaviour: delegate returns the integer parsed from the string
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("15")).thenReturn(15);
        Mockito.when(delegate.convert("5")).thenReturn(5);

        // ----- Inclusive case (minimum is allowed) -----
        Converter<Integer> inclusiveConverter = Converters.minimumValueConverter(delegate, minimum, true);

        // value equal to minimum should succeed
        Integer resultEqual = inclusiveConverter.convert("10");
        assertEquals(Integer.valueOf(10), resultEqual);
        // value greater than minimum should also succeed
        Integer resultGreater = inclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), resultGreater);

        // ----- Exclusive case (minimum is NOT allowed) -----
        Converter<Integer> exclusiveConverter = Converters.minimumValueConverter(delegate, minimum, false);

        // value greater than minimum should succeed
        Integer resultExclusiveGreater = exclusiveConverter.convert("15");
        assertEquals(Integer.valueOf(15), resultExclusiveGreater);

        // value equal to minimum should fail with IllegalArgumentException
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive minimum");
        } catch (IllegalArgumentException e) {
            // Just verify that an IllegalArgumentException is thrown; the exact message is not critical for the test
            assertThat(e.getMessage(), not(emptyOrNullString()));
        }

        // Verify delegate was invoked the expected number of times (4 calls in total)
        Mockito.verify(delegate, Mockito.times(4)).convert(Mockito.anyString());
    }
}
