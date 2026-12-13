package io.smallrye.config;

import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newEmptyValueConverter_12_SBTest {

    @Test
    public void testNewEmptyValueConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        // Act: obtain the empty‑value aware converter
        Converter<Integer> emptyConverter = Converters.newEmptyValueConverter(delegate);

        // Assert: non‑empty value is delegated correctly
        Integer result = emptyConverter.convert("42");
        assertEquals(Integer.valueOf(42), result);
        Mockito.verify(delegate, Mockito.times(1)).convert("42");

        // Assert: empty string yields null and does NOT delegate
        assertNull(emptyConverter.convert(""));
        // Assert: null input also yields null and does NOT delegate
        assertNull(emptyConverter.convert(null));

        // Verify that no further interactions with the delegate occurred
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
