package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.Optional;
import org.junit.Test;
import static org.junit.Assert.*;
import org.hamcrest.Matchers;
import static org.hamcrest.MatcherAssert.assertThat;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newOptionalConverter(Converter)}.
 */
public class Converters_newOptionalConverter_7_SBDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- non‑null conversion -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("input")).thenReturn("value");

        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);
        Optional<String> present = optionalConverter.convert("input");

        assertTrue("Optional should be present when delegate returns a non‑null value", present.isPresent());
        assertEquals("Optional should contain the delegate's value", "value", present.get());

        // ----- null conversion -----
        Mockito.when(delegate.convert("nullInput")).thenReturn(null);
        Optional<String> empty = optionalConverter.convert("nullInput");

        assertFalse("Optional should be empty when delegate returns null", empty.isPresent());

        // ----- null delegate handling -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            // The exact message is not part of the public contract, but it should mention the delegate.
            assertThat(e.getMessage(), Matchers.containsString("delegate"));
        }
    }
}
