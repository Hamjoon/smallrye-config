package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: a mock delegate that converts a non‑empty string to an Integer
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);

        // Act: create the empty‑value aware converter
        Converter<Integer> emptyAware = Converters.newEmptyValueConverter(delegate);

        // Assert: non‑empty values are delegated correctly
        Integer result = emptyAware.convert("123");
        assertThat(result, is(123));
        Mockito.verify(delegate, Mockito.times(1)).convert("123");

        // Assert: empty string yields null and does NOT delegate to the underlying converter
        assertThat(emptyAware.convert(""), is(nullValue()));
        // No additional interaction with the delegate for the empty string
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
