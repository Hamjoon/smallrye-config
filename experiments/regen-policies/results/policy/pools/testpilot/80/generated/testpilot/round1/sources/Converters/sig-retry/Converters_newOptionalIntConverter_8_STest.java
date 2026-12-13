package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_STest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange – create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // Act – obtain the OptionalInt converter
        Converter<OptionalInt> optionalConverter = Converters.newOptionalIntConverter(delegate);

        // 1. Normal conversion – delegate returns a non‑null Integer
        OptionalInt opt = optionalConverter.convert("42");
        assertTrue("OptionalInt should be present for value \"42\"", opt.isPresent());
        assertEquals("Converted value should be 42", 42, opt.getAsInt());

        // 2. Delegate returns null – should result in an empty OptionalInt
        OptionalInt optFromNull = optionalConverter.convert("null");
        assertFalse("OptionalInt should be empty when delegate returns null", optFromNull.isPresent());

        // 3. Input string is null – should result in an empty OptionalInt and never call the delegate
        OptionalInt optFromNullInput = optionalConverter.convert(null);
        assertFalse("OptionalInt should be empty for null input", optFromNullInput.isPresent());
        Mockito.verify(delegate, Mockito.never()).convert(null);

        // Verify that the delegate was invoked exactly once for the "null" string
        Mockito.verify(delegate, Mockito.times(1)).convert("null");
    }
}
