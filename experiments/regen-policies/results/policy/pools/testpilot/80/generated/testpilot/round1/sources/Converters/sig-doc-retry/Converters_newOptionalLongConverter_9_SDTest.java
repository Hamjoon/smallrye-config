package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import java.util.OptionalLong;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

public class Converters_newOptionalLongConverter_9_SDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // ----- 1. Normal conversion (delegate returns a non‑null Long) -----
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = (Converter<Long>) Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);

        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);
        OptionalLong opt = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present when delegate returns a value", opt.isPresent());
        assertEquals("OptionalLong value must match delegate result", 123L, opt.getAsLong());

        // ----- 2. Null conversion (delegate returns null) -----
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalLong emptyOpt = optionalConverter.convert("null");
        assertFalse("OptionalLong should be empty when delegate returns null", emptyOpt.isPresent());

        // ----- 3. Illegal argument (null delegate) -----
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegateConverter is null");
        } catch (NullPointerException expected) {
            // expected exception – optionally verify the message if ConfigMessages is used
        }
    }
}
