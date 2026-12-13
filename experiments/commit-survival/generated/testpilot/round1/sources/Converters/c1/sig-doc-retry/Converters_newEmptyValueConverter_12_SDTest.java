package io.smallrye.config;

import io.smallrye.config.Converters;
import org.eclipse.microprofile.config.spi.Converter;
import io.smallrye.config._private.ConfigMessages;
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
        // 1. Verify that a null delegate causes a NullPointerException with the
        //    expected message.
        // -----------------------------------------------------------------
        try {
            Converters.newEmptyValueConverter(null);
            fail("Expected NullPointerException when delegate is null");
        } catch (NullPointerException e) {
            assertEquals(ConfigMessages.msg.delegateConverterMustNotBeNull(), e.getMessage());
        }

        // -----------------------------------------------------------------
        // 2. Create a mock delegate converter and wrap it with the empty‑value
        //    converter.
        // -----------------------------------------------------------------
        @SuppressWarnings("unchecked")
        Converter<String> delegate = Mockito.mock(Converter.class);
        Mockito.when(delegate.convert("value")).thenReturn("converted");

        Converter<String> emptyValueConverter = Converters.newEmptyValueConverter(delegate);

        // -----------------------------------------------------------------
        // 3. Empty or null values must be short‑circuited to null without
        //    delegating.
        // -----------------------------------------------------------------
        assertNull("null input should yield null", emptyValueConverter.convert(null));
        assertNull("empty string input should yield null", emptyValueConverter.convert(""));

        // No interaction with the delegate for the two cases above.
        Mockito.verify(delegate, Mockito.never()).convert(Mockito.anyString());

        // -----------------------------------------------------------------
        // 4. Non‑empty values must be delegated and the result returned.
        // -----------------------------------------------------------------
        assertEquals("converted", emptyValueConverter.convert("value"));

        // Verify that the delegate was called exactly once with the non‑empty value.
        Mockito.verify(delegate, Mockito.times(1)).convert("value");
        Mockito.verifyNoMoreInteractions(delegate);
    }
}
