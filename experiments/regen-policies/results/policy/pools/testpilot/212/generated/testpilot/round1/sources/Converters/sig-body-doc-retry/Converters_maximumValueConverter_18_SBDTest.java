package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.Converter;
import io.smallrye.config.ConfigException;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;

public class Converters_maximumValueConverter_18_SBDTest {

    @Test
    public void testMaximumValueConverter() {
        // Mock a delegate converter that simply parses an Integer from the supplied String
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert(Mockito.anyString()))
                .thenAnswer(invocation -> Integer.valueOf(invocation.getArgument(0)));

        // Inclusive maximum: value equal to the maximum should be accepted
        Converter<Integer> inclusiveConverter = Converters.maximumValueConverter(delegate, 10, true);
        // Exclusive maximum: value equal to the maximum should be rejected
        Converter<Integer> exclusiveConverter = Converters.maximumValueConverter(delegate, 10, false);

        // Normal values below the maximum work for both converters
        assertEquals(Integer.valueOf(5), inclusiveConverter.convert("5"));
        assertEquals(Integer.valueOf(5), exclusiveConverter.convert("5"));

        // Value equal to the maximum works only for the inclusive converter
        assertEquals(Integer.valueOf(10), inclusiveConverter.convert("10"));
        try {
            exclusiveConverter.convert("10");
            fail("Expected ConfigException for value exceeding exclusive maximum");
        } catch (ConfigException | IllegalArgumentException e) {
            // Verify that the exception message mentions the maximum value (implementation‑specific)
            String msg = e.getMessage();
            assertThat(msg, anyOf(
                    containsString("10"),
                    containsString("maximum"),
                    containsString("exclusive")
            ));
        }

        // Verify that the delegate's convert method was invoked the expected number of times
        // (4 successful calls + 1 failing call = 5 total invocations)
        Mockito.verify(delegate, Mockito.times(5)).convert(Mockito.anyString());
    }
}
