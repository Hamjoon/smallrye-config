package io.smallrye.config;

import io.smallrye.config.Converter;
import io.smallrye.config.Converters;
import org.junit.Test;
import java.util.Optional;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_SBTest {

    @Test
    public void testNewOptionalConverter() {
        // Arrange: a mock delegate converter that upper‑cases a string
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("foo")).thenReturn("FOO");

        // Act: create the optional converter
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);

        // Assert: non‑null value is converted and wrapped in Optional
        Optional<String> present = optionalConverter.convert("foo");
        assertTrue("Optional should be present for non‑null input", present.isPresent());
        assertEquals("FOO", present.get());

        // Verify the delegate was invoked exactly once with the original value
        Mockito.verify(delegate).convert("foo");

        // Assert: null input yields Optional.empty and does not invoke the delegate
        Optional<String> empty = optionalConverter.convert(null);
        assertFalse("Optional should be empty for null input", empty.isPresent());

        // Verify the delegate was never called with a null argument
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.isNull());
    }
}
