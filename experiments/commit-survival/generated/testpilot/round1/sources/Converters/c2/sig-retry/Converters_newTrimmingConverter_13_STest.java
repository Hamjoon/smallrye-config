package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newTrimmingConverter(Converter)}.
 */
public class Converters_newTrimmingConverter_13_STest {

    @Test
    public void testNewTrimmingConverter() {
        // ----- arrange -------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = (Converter<String>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        Converter<String> trimmingConverter = Converters.newTrimmingConverter(delegate);

        // ----- act & assert: normal trimming ----------------------------------
        String result = trimmingConverter.convert("  value  ");
        assertEquals("converted", result);
        // delegate must have been called with the trimmed value only
        Mockito.verify(delegate).convert("value");

        // reset interactions to verify the next scenarios independently
        Mockito.reset(delegate);

        // ----- act & assert: null input ---------------------------------------
        assertNull(trimmingConverter.convert(null));
        // delegate must not be invoked for a null input
        Mockito.verifyNoInteractions(delegate);

        // ----- act & assert: empty (or whitespace‑only) input ----------------
        assertNull(trimmingConverter.convert("   "));
        // delegate must not be invoked for an empty‑after‑trim input
        Mockito.verifyNoInteractions(delegate);
    }
}
