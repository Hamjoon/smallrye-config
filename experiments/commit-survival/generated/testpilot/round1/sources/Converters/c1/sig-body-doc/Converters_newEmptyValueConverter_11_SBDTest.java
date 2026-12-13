package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Converters_newEmptyValueConverter_11_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- scenario 1: emptyValue is null -> the original delegate must be returned unchanged
        @SuppressWarnings("unchecked")
        Converter<String> delegateNull = (Converter<String>) Mockito.mock(Converter.class);
        Converter<String> resultWhenNull = Converters.newEmptyValueConverter(delegateNull, null);
        assertSame("When emptyValue is null the same delegate must be returned", delegateNull, resultWhenNull);

        // ----- scenario 2: emptyValue is non‑null -> a wrapper converter is created
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // delegate behaviour for a normal (non‑empty) value
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, "EMPTY");

        // the wrapper must NOT be the same instance as the delegate
        assertNotSame("Wrapper must be a different instance from the delegate", delegate, wrapper);

        // non‑empty input should be delegated unchanged
        assertEquals("converted", wrapper.convert("value"));
        Mockito.verify(delegate, Mockito.times(1)).convert("value");

        // empty input should return the configured empty value and must NOT delegate
        assertEquals("EMPTY", wrapper.convert(""));
        Mockito.verify(delegate, Mockito.never()).convert("");
    }
}
