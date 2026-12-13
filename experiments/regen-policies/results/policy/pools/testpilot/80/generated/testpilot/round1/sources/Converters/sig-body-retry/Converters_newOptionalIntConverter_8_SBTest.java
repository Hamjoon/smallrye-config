package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBTest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter for Integer values
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("empty")).thenReturn(null);

        // Act: obtain the OptionalInt converter from Converters
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: when the delegate returns a non‑null Integer, the result is present
        OptionalInt present = optionalIntConverter.convert("42");
        assertTrue("OptionalInt should be present for non‑null delegate result", present.isPresent());
        assertEquals("OptionalInt value should match delegate Integer", 42, present.getAsInt());

        // Assert: when the delegate returns null, the result is empty
        OptionalInt empty = optionalIntConverter.convert("empty");
        assertFalse("OptionalInt should be empty for null delegate result", empty.isPresent());

        // Verify: the delegate's convert method was invoked with the correct arguments
        Mockito.verify(delegate).convert("42");
        Mockito.verify(delegate).convert("empty");
    }
}
