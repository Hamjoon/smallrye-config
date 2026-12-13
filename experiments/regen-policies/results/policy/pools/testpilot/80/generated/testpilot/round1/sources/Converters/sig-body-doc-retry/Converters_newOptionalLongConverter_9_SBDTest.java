package io.smallrye.config;

import io.smallrye.config._private.ConfigMessages;
import io.smallrye.config.spi.Converter;
import org.junit.Test;
import org.mockito.Mockito;

import java.util.OptionalLong;

import static org.junit.Assert.*;

public class Converters_newOptionalLongConverter_9_SBDTest {

    @Test
    public void testNewOptionalLongConverter() {
        // -------------------------------------------------
        // 1. Normal behaviour – delegate returns a Long value
        // -------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Long> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("123")).thenReturn(123L);

        Converter<OptionalLong> optionalConverter = Converters.newOptionalLongConverter(delegate);
        assertNotNull("The returned converter must not be null", optionalConverter);

        OptionalLong present = optionalConverter.convert("123");
        assertTrue("OptionalLong should be present when delegate returns a non‑null Long", present.isPresent());
        assertEquals("OptionalLong value must match the delegate's Long value", 123L, present.getAsLong());

        // -------------------------------------------------
        // 2. Null handling – delegate returns null
        // -------------------------------------------------
        Mockito.when(delegate.convert("null")).thenReturn(null);
        OptionalLong empty = optionalConverter.convert("null");
        assertFalse("OptionalLong must be empty when delegate returns null", empty.isPresent());

        // -------------------------------------------------
        // 3. Defensive programming – null delegate
        // -------------------------------------------------
        try {
            Converters.newOptionalLongConverter(null);
            fail("Expected NullPointerException when delegate converter is null");
        } catch (NullPointerException e) {
            assertEquals("Exception message must match ConfigMessages.msgConverterIsNull()",
                    ConfigMessages.msg().msgConverterIsNull(), e.getMessage());
        }
    }
}
