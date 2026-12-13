package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

import java.util.Optional;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_SBDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- normal behaviour -------------------------------------------------
        // Mock a delegate converter that returns a non‑null value for "hello"
        // and null for "none".
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("hello")).thenReturn("hello");
        Mockito.when(delegate.convert("none")).thenReturn(null);

        // Create the optional‑wrapping converter.
        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);
        assertNotNull("The optional converter must not be null", optionalConverter);

        // When the delegate returns a value, the wrapper must return Optional.of(value).
        Optional<String> present = optionalConverter.convert("hello");
        assertTrue("Optional should be present for non‑null delegate result", present.isPresent());
        assertEquals("hello", present.get());

        // When the delegate returns null, the wrapper must return Optional.empty().
        Optional<String> empty = optionalConverter.convert("none");
        assertFalse("Optional should be empty for null delegate result", empty.isPresent());

        // ----- null delegate handling -------------------------------------------
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // The message is produced by ConfigMessages; we only assert that it mentions the delegate.
            assertThat(e.getMessage(), Matchers.containsString("delegate"));
        }
    }
}
