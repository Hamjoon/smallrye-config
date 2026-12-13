package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

public class Converters_maximumValueConverter_18_SDTest {

    @Test
    public void testMaximumValueConverter() {
        // Mock a simple integer delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("9")).thenReturn(9);
        Mockito.when(delegate.convert("10")).thenReturn(10);
        Mockito.when(delegate.convert("11")).thenReturn(11);

        // Inclusive = true: values up to and including the maximum are accepted
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(delegate, 10, true);
        assertEquals(Integer.valueOf(9), inclusiveConverter.convert("9"));
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            inclusiveConverter.convert("11");
            fail("Expected IllegalArgumentException for value exceeding inclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.maxValue(10, true)));
        }

        // Inclusive = false: only values strictly less than the maximum are accepted
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(delegate, 10, false);
        assertEquals(Integer.valueOf(9), exclusiveConverter.convert("9"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected IllegalArgumentException for value equal to exclusive maximum");
        } catch (IllegalArgumentException e) {
            assertThat(e.getMessage(),
                    Matchers.containsString(ConfigMessages.msg.maxValue(10, false)));
        }
    }
}
