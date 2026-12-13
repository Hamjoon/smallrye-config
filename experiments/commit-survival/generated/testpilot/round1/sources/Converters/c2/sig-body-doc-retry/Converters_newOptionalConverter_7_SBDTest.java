package io.smallrye.config;

import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_SBDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- 1. delegate returns a non‑null value -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("input")).thenReturn("converted");

        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);
        Optional<String> present = optionalConverter.convert("input");
        assertTrue("Optional should contain a value", present.isPresent());
        assertEquals("converted", present.get());

        // ----- 2. delegate returns null -----
        Mockito.when(delegate.convert("nullInput")).thenReturn(null);
        Optional<String> empty = optionalConverter.convert("nullInput");
        assertFalse("Optional should be empty when delegate returns null", empty.isPresent());

        // ----- 3. null delegate causes NPE -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException expected) {
            // expected exception – optionally verify the message if the implementation provides one
        }
    }
}
