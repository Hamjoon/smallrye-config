package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;

import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.mockito.Mockito.*;

public class Converters_newEmptyValueConverter_11_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Mock a delegate converter for String values
        @SuppressWarnings("unchecked")
        Converter<String> delegate = mock(Converter.class);
        when(delegate.convert("foo")).thenReturn("convertedFoo");

        // 1. When emptyValue is non‑null we should get a wrapper that returns the empty value
        //    for an empty input and delegates otherwise.
        String emptyValue = "EMPTY";
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyValue);

        // The wrapper must be a different instance from the delegate
        assertNotSame("Wrapper should not be the same instance as the delegate", delegate, wrapper);

        // Empty input should yield the configured empty value
        assertThat("Empty input should be converted to the configured empty value",
                wrapper.convert(""), Matchers.is(emptyValue));

        // Non‑empty input should be delegated to the original converter
        assertThat("Non‑empty input should be delegated to the original converter",
                wrapper.convert("foo"), Matchers.is("convertedFoo"));

        // Verify that the delegate was called exactly once for the non‑empty value
        verify(delegate, times(1)).convert("foo");
        verifyNoMoreInteractions(delegate);

        // 2. When emptyValue is null the original delegate should be returned unchanged.
        Converter<String> same = Converters.newEmptyValueConverter(delegate, null);
        assertSame("When emptyValue is null the original delegate must be returned", delegate, same);
    }
}
