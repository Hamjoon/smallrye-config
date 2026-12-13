package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_STest {

    @Test
    public void testNewOptionalConverter() {
        // Arrange – a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // Act – create the optional converter and use it
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);

        // Assert – non‑null conversion yields an Optional containing the value
        Optional<String> present = optionalConverter.convert("value");
        assertTrue("Optional should be present for non‑null delegate result", present.isPresent());
        assertEquals("converted", present.get());

        // Assert – null conversion yields an empty Optional
        Optional<String> empty = optionalConverter.convert("null");
        assertFalse("Optional should be empty for null delegate result", empty.isPresent());

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("value");
        Mockito.verify(delegate).convert("null");
    }
}
