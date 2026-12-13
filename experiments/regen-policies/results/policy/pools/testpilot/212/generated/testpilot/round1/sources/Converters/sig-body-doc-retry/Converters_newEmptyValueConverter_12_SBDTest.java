package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SBDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate converter that simply returns the upper‑cased value
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("VALUE");

        // Act: wrap the delegate with the empty‑value handling converter
        Converter<String> emptyAware = Converters.newEmptyValueConverter(delegate);

        // Assert: null input yields null without delegating
        assertNull("Converter should return null for null input", emptyAware.convert(null));
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.any());

        // Assert: empty string input yields null without delegating
        assertNull("Converter should return null for empty string input", emptyAware.convert(""));
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.any());

        // Assert: non‑empty input is delegated correctly
        String result = emptyAware.convert("value");
        assertThat("Non‑empty input should be delegated to the delegate converter",
                result, is("VALUE"));
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
    }
}
