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
public class Converters_newEmptyValueConverter_11_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // ----- case 1: emptyValue == null -> should return the original delegate -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Converter<String> resultWhenNull = Converters.newEmptyValueConverter(delegate, null);
        assertSame("When emptyValue is null the original delegate must be returned", delegate, resultWhenNull);

        // ----- case 2: emptyValue != null -> should wrap the delegate -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate2 = Mockito.mock(Converter.class);
        // Define delegate behaviour for a non‑empty input
        Mockito.when(delegate2.convert("foo")).thenReturn("convertedFoo");

        String emptyReplacement = "default";
        Converter<String> wrapper = Converters.newEmptyValueConverter(delegate2, emptyReplacement);
        assertNotSame("When emptyValue is non‑null a new wrapper must be created", delegate2, wrapper);

        // Empty input should yield the configured empty value
        assertEquals("Empty input must be replaced by the configured empty value",
                emptyReplacement, wrapper.convert(""));

        // Non‑empty input must be delegated unchanged
        assertEquals("Non‑empty input must be delegated to the original converter",
                "convertedFoo", wrapper.convert("foo"));

        // Verify that the delegate was only called for the non‑empty value
        Mockito.verify(delegate2, Mockito.times(1)).convert("foo");
        Mockito.verify(delegate2, Mockito.never()).convert("");
    }
}
