package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_11_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // -------------------------------------------------
        // 1. When emptyValue is null the original delegate is returned
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegateNull = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegateNull.convert("abc")).thenReturn("abcConverted");

        Converter<String> resultNull = Converters.newEmptyValueConverter(delegateNull, null);
        assertSame("Delegate should be returned unchanged when emptyValue is null", delegateNull, resultNull);

        // -------------------------------------------------
        // 2. When emptyValue is non‑null a wrapper converter is created
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("valueConverted");

        String emptyMarker = "EMPTY";
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate, emptyMarker);

        // The wrapper must not be the same instance as the delegate
        assertNotSame("A new wrapper converter should be created when emptyValue is non‑null", delegate, wrapper);

        // Empty input should yield the configured empty value
        assertEquals("Wrapper should return the configured empty value for empty input",
                emptyMarker, wrapper.convert(""));

        // Non‑empty input should be delegated
        assertEquals("Wrapper should delegate conversion for non‑empty input",
                "valueConverted", wrapper.convert("value"));

        // Verify that the delegate was only invoked for the non‑empty case
        Mockito.verify(delegate).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
