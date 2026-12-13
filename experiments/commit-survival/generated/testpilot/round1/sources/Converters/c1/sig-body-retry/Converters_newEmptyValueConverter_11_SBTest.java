package io.smallrye.config;

import io.smallrye.config.Converter;               // fixed import
import org.junit.Test;
import org.mockito.Mockito;

import static org.junit.Assert.*;

public class Converters_newEmptyValueConverter_11_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- case 1: emptyValue == null -> should return the delegate unchanged -----
        @SuppressWarnings("unchecked")
        Converter<String> delegateNull = Mockito.mock(Converter.class);
        Converter<String> resultNull = Converters.newEmptyValueConverter(delegateNull, null);
        // the same instance must be returned
        assertSame("When emptyValue is null the delegate must be returned unchanged", delegateNull, resultNull);

        // ----- case 2: emptyValue != null -> should wrap the delegate in an EmptyValueConverter -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        // define behaviour for a non‑empty input
        Mockito.when(delegate.convert("foo")).thenReturn("FOO");

        String emptyValue = "EMPTY";
        Converter<String> result = Converters.newEmptyValueConverter(delegate, emptyValue);

        // must not be the same instance as the delegate
        assertNotSame("When emptyValue is non‑null a new converter must be created", delegate, result);
        // the concrete class should be the internal EmptyValueConverter implementation
        assertTrue("Resulting converter should be an EmptyValueConverter",
                result.getClass().getSimpleName().contains("EmptyValueConverter")
                        || result.getClass().getName().contains("EmptyValueConverter"));

        // conversion of an empty string must yield the configured empty value
        assertEquals("Empty input should be mapped to the configured empty value",
                emptyValue, result.convert(""));

        // conversion of a non‑empty string must be delegated to the original converter
        assertEquals("Non‑empty input must be delegated to the original converter",
                "FOO", result.convert("foo"));
        // verify that the delegate was called exactly once with the non‑empty value
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");
        // delegate must not be called for the empty string
        Mockito.verify(delegate, Mockito.never()).convert("");
    }
}
