package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_STest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // The empty value that should be returned for empty input
        String emptyValue = "EMPTY";

        // Act: create the wrapper converter
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyValue);

        // 1. Empty input should yield the configured empty value
        String resultForEmpty = wrapper.convert("");
        assertThat("Empty input should return the configured empty value",
                resultForEmpty, is(emptyValue));

        // 2. Non‑empty input should be delegated to the original converter
        String resultForValue = wrapper.convert("value");
        assertThat("Non‑empty input should be delegated to the original converter",
                resultForValue, is("converted"));

        // Verify that the delegate was *not* called for the empty string
        Mockito.verify(delegate, Mockito.never()).convert("");

        // Verify that the delegate was called exactly once for the non‑empty string
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
    }
}
