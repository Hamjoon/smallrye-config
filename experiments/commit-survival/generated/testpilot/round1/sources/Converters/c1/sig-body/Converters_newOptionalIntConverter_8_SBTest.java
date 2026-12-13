package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.OptionalInt;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalIntConverter(Converter)}.
 */
public class Converters_newOptionalIntConverter_8_SBTest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate Converter<Integer>
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        // Define behaviour for two distinct inputs
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("null")).thenReturn(null);

        // Act: obtain the OptionalInt converter
        Converter<OptionalInt> optionalConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: normal conversion yields a present OptionalInt
        OptionalInt present = optionalConverter.convert("42");
        assertTrue("OptionalInt should be present for value \"42\"", present.isPresent());
        assertEquals("OptionalInt value should be 42", 42, present.getAsInt());

        // Assert: null conversion yields an empty OptionalInt
        OptionalInt empty = optionalConverter.convert("null");
        assertFalse("OptionalInt should be empty for a null delegate result", empty.isPresent());

        // Verify that the delegate was invoked with the expected arguments
        Mockito.verify(delegate).convert("42");
        Mockito.verify(delegate).convert("null");
    }
}
