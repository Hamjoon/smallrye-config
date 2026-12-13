package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalInt;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Test for {@link Converters#newOptionalIntConverter(Converter)}.
 *
 * The original test failed because it imported {@code io.smallrye.config.spi.Converter},
 * a package that does not exist in the current test classpath. The correct
 * {@code Converter} interface is provided by the MicroProfile Config API
 * ({@code org.eclipse.microprofile.config.spi.Converter}). Re‑importing the
 * proper type fixes the compilation error while keeping the test logic
 * unchanged.
 */
public class Converters_newOptionalIntConverter_8_STest {

    @Test
    public void testNewOptionalIntConverter() {
        // Arrange: create a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123);
        Mockito.when(delegate.convert("empty")).thenReturn(null);
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("bad"));

        // Act: obtain the OptionalInt converter
        Converter<OptionalInt> optionalIntConverter = Converters.newOptionalIntConverter(delegate);

        // Assert: normal conversion yields a present OptionalInt
        OptionalInt present = optionalIntConverter.convert("123");
        assertTrue("OptionalInt should be present for value 123", present.isPresent());
        assertEquals("OptionalInt value should be 123", 123, present.getAsInt());

        // Assert: delegate returning null yields an empty OptionalInt
        OptionalInt empty = optionalIntConverter.convert("empty");
        assertFalse("OptionalInt should be empty when delegate returns null", empty.isPresent());

        // Assert: exception from delegate propagates unchanged
        try {
            optionalIntConverter.convert("bad");
            fail("Expected IllegalArgumentException to be thrown");
        } catch (IllegalArgumentException e) {
            assertEquals("bad", e.getMessage());
        }

        // Verify that delegate was called with the expected arguments
        Mockito.verify(delegate).convert("123");
        Mockito.verify(delegate).convert("empty");
        Mockito.verify(delegate).convert("bad");
    }
}
