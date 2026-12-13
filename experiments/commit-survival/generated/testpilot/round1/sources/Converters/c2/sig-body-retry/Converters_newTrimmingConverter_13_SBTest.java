package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SBTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: a mock delegate converter that simply returns the received value
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("value");

        // Act: create the trimming converter and invoke it with a padded string
        Converter<String> trimming = Converters.newTrimmingConverter(delegate);
        String trimmedResult = trimming.convert("  value  ");

        // Assert: the result should be the delegate's return value
        assertEquals("value", trimmedResult);
        // Verify that the delegate was called with the trimmed string, not the original
        Mockito.verify(delegate).convert("value");

        // Additional scenario: passing null should yield null and not invoke the delegate
        assertNull(trimming.convert(null));
        Mockito.verify(delegate, Mockito.never()).convert(null);
    }
}
