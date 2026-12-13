package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter, Object)}.
 */
public class Converters_newEmptyValueConverter_11_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // -----------------------------------------------------------------
        // Arrange – a mock delegate converter for String values
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("foo")).thenReturn("FOO");

        // -----------------------------------------------------------------
        // 1. When the empty value is null the method must return the delegate
        // -----------------------------------------------------------------
        Converter<String> resultWhenNull = Converters.newEmptyValueConverter(delegate, null);
        assertSame("When emptyValue is null the original delegate must be returned",
                delegate, resultWhenNull);

        // -----------------------------------------------------------------
        // 2. When the empty value is non‑null a new converter must be created
        // -----------------------------------------------------------------
        String emptyValue = "EMPTY";
        Converter<String> result = Converters.newEmptyValueConverter(delegate, emptyValue);
        assertNotSame("A new converter instance must be created when emptyValue is non‑null",
                delegate, result);

        // The new converter should return the supplied empty value for an empty string
        assertEquals("The converter must return the configured empty value for an empty input",
                emptyValue, result.convert(""));

        // For non‑empty input it must delegate to the original converter
        assertEquals("The converter must delegate to the original converter for non‑empty input",
                "FOO", result.convert("foo"));

        // Verify that the delegate was only invoked for the non‑empty value
        Mockito.verify(delegate, Mockito.times(1)).convert("foo");
        Mockito.verify(delegate, Mockito.never()).convert("");
    }
}
