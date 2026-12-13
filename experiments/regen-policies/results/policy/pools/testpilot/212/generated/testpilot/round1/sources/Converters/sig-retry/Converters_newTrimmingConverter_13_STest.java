package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import static org.hamcrest.MatcherAssert.assertThat;
import static org.hamcrest.Matchers.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_STest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // Stub the delegate to return a known value when called with the trimmed string
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: obtain the trimming converter
        Converter<String> trimming = Converters.newTrimmingConverter(delegate);

        // 1. Normal case – input with surrounding whitespace should be trimmed before delegation
        String result = trimming.convert("  value  ");
        assertEquals("converted", result);
        // Verify that the delegate received the trimmed value
        Mockito.verify(delegate).convert("value");

        // 2. Already‑trimmed input – delegate should receive the same string unchanged
        Mockito.reset(delegate);
        Mockito.when(delegate.convert("alreadyTrimmed")).thenReturn("ok");
        result = trimming.convert("alreadyTrimmed");
        assertEquals("ok", result);
        Mockito.verify(delegate).convert("alreadyTrimmed");

        // 3. Null input – should return null and never invoke the delegate
        Mockito.reset(delegate);
        result = trimming.convert(null);
        assertNull(result);
        Mockito.verifyNoInteractions(delegate);
    }
}
