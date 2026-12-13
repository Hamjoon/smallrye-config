package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.Optional;

import static org.junit.Assert.*;

public class Converters_newOptionalConverter_7_STest {

    @Test
    public void testNewOptionalConverter() {
        // Arrange – a mock delegate converter
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = (Converter<Integer>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);
        Mockito.when(delegate.convert("null")).thenReturn(null);
        Mockito.when(delegate.convert("bad")).thenThrow(new IllegalArgumentException("bad"));

        // Act – create the optional converter
        Converter<Optional<Integer>> optionalConverter = Converters.newOptionalConverter(delegate);

        // Assert – normal conversion yields a present Optional
        Optional<Integer> present = optionalConverter.convert("42");
        assertTrue("Optional should be present for a non‑null conversion", present.isPresent());
        assertEquals(Integer.valueOf(42), present.get());

        // Assert – a null result from the delegate yields an empty Optional
        Optional<Integer> empty = optionalConverter.convert("null");
        assertFalse("Optional should be empty when delegate returns null", empty.isPresent());

        // Assert – exceptions from the delegate are propagated unchanged
        try {
            optionalConverter.convert("bad");
            fail("Expected IllegalArgumentException to be propagated");
        } catch (IllegalArgumentException e) {
            assertEquals("bad", e.getMessage());
        }
    }
}
