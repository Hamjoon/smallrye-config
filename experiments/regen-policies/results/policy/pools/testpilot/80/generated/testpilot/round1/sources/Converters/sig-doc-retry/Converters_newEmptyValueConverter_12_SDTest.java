package io.smallrye.config;

import io.smallrye.config.Converters;
import io.smallrye.config._private.ConfigMessages;
import org.eclipse.microprofile.config.spi.Converter;
import org.junit.Test;
import static org.junit.Assert.*;
import org.mockito.Mockito;

/**
 * Tests for {@link Converters#newEmptyValueConverter(Converter)}.
 */
public class Converters_newEmptyValueConverter_12_SDTest {

    @Test
    public void testNewEmptyValueConverter() {
        // -----------------------------------------------------------------
        // 1. Verify that a null delegate causes an IllegalArgumentException
        // -----------------------------------------------------------------
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected IllegalArgumentException when delegate is null");
        } catch (IllegalArgumentException e) {
            // The message should come from ConfigMessages
            assertEquals(ConfigMessages.msgConverterIsNull(), e.getMessage());
        }

        // --------------------------------------------------------------
        // 2. Normal behaviour – delegate is called only for non‑empty values
        // --------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<Integer> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("42")).thenReturn(42);

        Converter<Integer> wrapper = Converters.newEmptyValueConverter(delegate);

        // non‑empty value – delegate should be invoked
        assertEquals(Integer.valueOf(42), wrapper.convert("42"));

        // empty string – should return null without delegating
        assertNull(wrapper.convert(""));

        // null input – should also return null without delegating
        assertNull(wrapper.convert(null));

        // Verify interactions with the mock
        Mockito.verify(delegate).convert("42");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
