package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_SBTest {

    @Test
    public void testNewTrimmingConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        // The delegate should return a known value when given the trimmed input
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        // Act: wrap the delegate with the trimming converter
        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);
        String result = trimmingConverter.convert("  value  ");

        // Assert: the result comes from the delegate and the delegate received the trimmed string
        assertEquals("converted", result);
        Mockito.verify(delegate).convert("value");
    }
}
