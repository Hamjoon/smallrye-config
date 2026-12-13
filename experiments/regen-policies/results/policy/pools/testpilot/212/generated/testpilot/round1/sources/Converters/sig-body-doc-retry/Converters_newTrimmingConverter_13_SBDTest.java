package io.smallrye.config;

import io.smallrye.config.spi.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SBDTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: a mock delegate converter that simply returns the received value
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("value");

        // Act: create the trimming converter and invoke it with a string that needs trimming
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String trimmedResult = trimmingConverter.convert("  value  ");

        // Assert: the result is the delegate's return value and the delegate received a trimmed string
        assertEquals("value", trimmedResult);
        Mockito.verify(delegate).convert("value");

        // Reset mock to verify behaviour for a null input
        Mockito.reset(delegate);

        // Act: invoke the trimming converter with null
        String nullResult = trimmingConverter.convert(null);

        // Assert: null input yields null output and the delegate is never called
        assertNull(nullResult);
        Mockito.verifyNoInteractions(delegate);
    }
}
