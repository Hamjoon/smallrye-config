package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;   // <-- corrected import
import org.junit.Test;
import static org.junit.Assert.*;
import java.util.Optional;
import org.mockito.Mockito;

public class Converters_newOptionalConverter_7_SDTest {

    @Test
    public void testNewOptionalConverter() {
        // ----- normal behaviour with a non‑null delegate -----
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");
        Mockito.when(delegate.convert("null")).thenReturn(null);

        Converter<Optional<String>> optionalConverter = Converters.newOptionalConverter(delegate);
        assertNotNull("The optional converter must not be null", optionalConverter);

        // delegate returns a non‑null value → Optional.of(...)
        Optional<String> present = optionalConverter.convert("value");
        assertTrue("Optional should be present when delegate returns a value", present.isPresent());
        assertEquals("converted", present.get());

        // delegate returns null → Optional.empty()
        Optional<String> empty = optionalConverter.convert("null");
        assertFalse("Optional should be empty when delegate returns null", empty.isPresent());

        // ----- behaviour when the delegate itself is null -----
        try {
            Converters.newOptionalConverter(null);
            fail("Expected an IllegalArgumentException when delegate converter is null");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages.msgConverterIsNull()
            // We only assert that a message is present; the exact text is implementation‑specific.
            assertNotNull("Exception message must not be null", e.getMessage());
        }
    }
}
